package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceDailyDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceRecordDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceScheduleDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceShiftDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceDailyMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceRecordMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceScheduleMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceShiftMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import static java.math.BigDecimal.ZERO;

/**
 * 考勤日汇总 Service 实现
 */
@Service
@Validated
@Slf4j
public class BpmAttendanceDailyServiceImpl implements BpmAttendanceDailyService {

    @Resource
    private BpmAttendanceRecordMapper attendanceRecordMapper;

    @Resource
    private BpmAttendanceDailyMapper dailyMapper;

    @Resource
    private BpmAttendanceScheduleMapper scheduleMapper;

    @Resource
    private BpmAttendanceShiftMapper shiftMapper;

    /** 无排班/无班次时的兜底上班时间 */
    private static final LocalTime DEFAULT_CHECK_IN_TIME = LocalTime.of(9, 0);
    /** 无排班/无班次时的兜底下班时间 */
    private static final LocalTime DEFAULT_CHECK_OUT_TIME = LocalTime.of(18, 0);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int calculateDailySummary(LocalDate date) {
        // 1. 查询该日期所有打卡记录
        List<BpmAttendanceRecordDO> allRecords = attendanceRecordMapper.selectList(
                new LambdaQueryWrapper<BpmAttendanceRecordDO>()
                        .eq(BpmAttendanceRecordDO::getAttendanceDate, date)
                        .orderByAsc(BpmAttendanceRecordDO::getCheckTime)
        );

        // 2. 按员工分组
        Map<Long, List<BpmAttendanceRecordDO>> userRecordsMap = allRecords.stream()
                .collect(Collectors.groupingBy(BpmAttendanceRecordDO::getUserId));

        // 3. 查询当天所有排班（覆盖缺勤员工）
        List<BpmAttendanceScheduleDO> schedules = scheduleMapper.selectList(
                new LambdaQueryWrapper<BpmAttendanceScheduleDO>()
                        .eq(BpmAttendanceScheduleDO::getScheduleDate, date)
                        .gt(BpmAttendanceScheduleDO::getShiftId, 0) // shiftId=0 表示休息
        );
        // 合并：排班中的用户 + 有打卡记录的用户
        Set<Long> allUserIds = new HashSet<>(userRecordsMap.keySet());
        for (BpmAttendanceScheduleDO sch : schedules) {
            allUserIds.add(sch.getUserId());
        }

        if (allUserIds.isEmpty()) {
            log.info("[calculateDailySummary] {} 无打卡记录且无排班", date);
            return 0;
        }

        // 4. 预加载排班 → 班次映射，避免 N+1 查询
        Map<Long, BpmAttendanceScheduleDO> scheduleMap = schedules.stream()
                .collect(Collectors.toMap(BpmAttendanceScheduleDO::getUserId, s -> s, (a, b) -> a));
        Set<Long> shiftIds = schedules.stream()
                .map(BpmAttendanceScheduleDO::getShiftId)
                .collect(Collectors.toSet());
        Map<Long, BpmAttendanceShiftDO> shiftMap = shiftIds.isEmpty() ? Collections.emptyMap()
                : shiftMapper.selectBatchIds(shiftIds).stream()
                .collect(Collectors.toMap(BpmAttendanceShiftDO::getId, s -> s, (a, b) -> a));

        int processedCount = 0;

        // 5. 逐个员工计算汇总
        for (Long userId : allUserIds) {
            List<BpmAttendanceRecordDO> records = userRecordsMap.getOrDefault(userId, Collections.emptyList());
            BpmAttendanceScheduleDO schedule = scheduleMap.get(userId);
            BpmAttendanceShiftDO shift = schedule != null ? shiftMap.get(schedule.getShiftId()) : null;
            try {
                processUserDaily(userId, date, records, shift);
                processedCount++;
            } catch (Exception e) {
                log.error("[calculateDailySummary] 处理员工 {} 的 {} 汇总失败", userId, date, e);
            }
        }

        return processedCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateDailySummaryForUser(Long userId, LocalDate date) {
        // 1. 查询该用户该日的打卡记录
        List<BpmAttendanceRecordDO> records = attendanceRecordMapper.selectByUserIdAndDate(userId, date);

        // 2. 查询排班 → 班次
        BpmAttendanceScheduleDO schedule = scheduleMapper.selectByUserIdAndDate(userId, date);
        BpmAttendanceShiftDO shift = null;
        if (schedule != null && schedule.getShiftId() != null && schedule.getShiftId() > 0) {
            shift = shiftMapper.selectById(schedule.getShiftId());
        }

        // 3. 计算并更新
        processUserDaily(userId, date, records, shift);
    }

    /**
     * 处理单个员工单天的考勤汇总
     *
     * @param userId  员工 ID
     * @param date    日期
     * @param records 该员工当天的打卡记录（可能为空列表，表示缺勤）
     * @param shift   该员工当天的班次配置（可能为 null，则使用默认时间）
     */
    private void processUserDaily(Long userId, LocalDate date, List<BpmAttendanceRecordDO> records,
                                  BpmAttendanceShiftDO shift) {
        // 取班次时间，无班次则用默认值
        LocalTime shiftCheckInTime = shift != null && shift.getCheckInTime() != null
                ? shift.getCheckInTime() : DEFAULT_CHECK_IN_TIME;
        LocalTime shiftCheckOutTime = shift != null && shift.getCheckOutTime() != null
                ? shift.getCheckOutTime() : DEFAULT_CHECK_OUT_TIME;
        // 迟到/早退容忍分钟数
        int lateTolerance = shift != null && shift.getLateMinutes() != null ? shift.getLateMinutes() : 0;
        int earlyTolerance = shift != null && shift.getEarlyMinutes() != null ? shift.getEarlyMinutes() : 0;

        // 查找签到和签退记录
        BpmAttendanceRecordDO checkInRecord = records.stream()
                .filter(r -> r.getType() != null && r.getType() == 1)
                .findFirst().orElse(null);

        BpmAttendanceRecordDO checkOutRecord = records.stream()
                .filter(r -> r.getType() != null && r.getType() == 2)
                .reduce((first, second) -> second) // 取最后一条签退记录
                .orElse(null);

        // 外出次数
        int outsideCount = (int) records.stream()
                .filter(r -> r.getType() != null && r.getType() == 3)
                .count();

        // 计算签到状态
        LocalDateTime checkInTime = checkInRecord != null ? checkInRecord.getCheckTime() : null;
        int checkInStatus = calculateCheckInStatus(checkInTime, date, shiftCheckInTime, lateTolerance);

        // 计算签退状态
        LocalDateTime checkOutTime = checkOutRecord != null ? checkOutRecord.getCheckTime() : null;
        int checkOutStatus = calculateCheckOutStatus(checkOutTime, date, shiftCheckOutTime, shiftCheckInTime, earlyTolerance);

        // 计算工作时长
        BigDecimal workHours = calculateWorkHours(checkInTime, checkOutTime);

        // 计算加班时长
        BigDecimal overtimeHours = calculateOvertimeHours(checkOutTime, date, shiftCheckOutTime, shiftCheckInTime);

        // 计算当日结果
        int result = calculateDayResult(checkInStatus, checkOutStatus);

        // 考勤组 ID 和班次 ID
        Long groupId = !records.isEmpty() ? records.get(0).getGroupId()
                : (shift != null ? shift.getGroupId() : null);
        Long shiftId = shift != null ? shift.getId() : null;

        // 查询是否已有记录（重复计算时更新，不重复插入）
        BpmAttendanceDailyDO existing = dailyMapper.selectByUserIdAndDate(userId, date);

        if (existing != null) {
            // 更新（保留已确认的请假/出差等结果，不覆盖）
            if (existing.getResult() != null && existing.getResult() >= 2) {
                // result >= 2 表示休息/请假/出差，由审批流程设置，打卡汇总不覆盖
                return;
            }
            existing.setShiftId(shiftId);
            existing.setCheckInTime(checkInTime);
            existing.setCheckInStatus(checkInStatus);
            existing.setCheckOutTime(checkOutTime);
            existing.setCheckOutStatus(checkOutStatus);
            existing.setWorkHours(workHours);
            existing.setOvertimeHours(overtimeHours);
            existing.setOutsideCount(outsideCount);
            existing.setResult(result);
            dailyMapper.updateById(existing);
        } else {
            BpmAttendanceDailyDO daily = BpmAttendanceDailyDO.builder()
                    .userId(userId)
                    .groupId(groupId)
                    .shiftId(shiftId)
                    .attendanceDate(date)
                    .checkInTime(checkInTime)
                    .checkInStatus(checkInStatus)
                    .checkOutTime(checkOutTime)
                    .checkOutStatus(checkOutStatus)
                    .workHours(workHours)
                    .overtimeHours(overtimeHours)
                    .outsideCount(outsideCount)
                    .result(result)
                    .confirmed(false)
                    .build();
            dailyMapper.insert(daily);
        }
    }

    /**
     * 计算签到状态
     * 0=正常，1=迟到，3=缺卡
     */
    private int calculateCheckInStatus(LocalDateTime checkInTime, LocalDate date,
                                       LocalTime shiftCheckIn, int lateTolerance) {
        if (checkInTime == null) return 3; // 缺卡
        LocalDateTime standardTime = LocalDateTime.of(date, shiftCheckIn).plusMinutes(lateTolerance);
        if (checkInTime.isAfter(standardTime)) return 1; // 迟到（超过容忍分钟数）
        return 0; // 正常
    }

    /**
     * 计算签退状态（支持夜班跨天：下班时间 < 上班时间，标准下班时间顺延到次日）
     * 0=正常，2=早退，3=缺卡
     */
    private int calculateCheckOutStatus(LocalDateTime checkOutTime, LocalDate date,
                                        LocalTime shiftCheckOut, LocalTime shiftCheckIn, int earlyTolerance) {
        if (checkOutTime == null) return 3; // 缺卡
        LocalDateTime standardTime;
        if (shiftCheckIn != null && shiftCheckOut.isBefore(shiftCheckIn)) {
            // 夜班跨天：标准下班时间在次日
            standardTime = LocalDateTime.of(date.plusDays(1), shiftCheckOut).minusMinutes(earlyTolerance);
        } else {
            standardTime = LocalDateTime.of(date, shiftCheckOut).minusMinutes(earlyTolerance);
        }
        if (checkOutTime.isBefore(standardTime)) return 2; // 早退（超过容忍分钟数）
        return 0; // 正常
    }

    /**
     * 计算实际工作时长（小时）
     */
    private BigDecimal calculateWorkHours(LocalDateTime checkIn, LocalDateTime checkOut) {
        if (checkIn == null || checkOut == null) return BigDecimal.ZERO;
        long minutes = Duration.between(checkIn, checkOut).toMinutes();
        if (minutes <= 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP);
    }

    /**
     * 计算加班时长（支持夜班跨天）
     */
    private BigDecimal calculateOvertimeHours(LocalDateTime checkOutTime, LocalDate date,
                                              LocalTime shiftCheckOut, LocalTime shiftCheckIn) {
        if (checkOutTime == null) return BigDecimal.ZERO;
        LocalDateTime standardOut;
        if (shiftCheckIn != null && shiftCheckOut.isBefore(shiftCheckIn)) {
            standardOut = LocalDateTime.of(date.plusDays(1), shiftCheckOut);
        } else {
            standardOut = LocalDateTime.of(date, shiftCheckOut);
        }
        if (!checkOutTime.isAfter(standardOut)) return BigDecimal.ZERO;
        long minutes = Duration.between(standardOut, checkOutTime).toMinutes();
        return BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP);
    }

    /**
     * 计算当日结果
     * 0=正常，1=异常（有迟到/早退/缺卡）
     */
    private int calculateDayResult(int checkInStatus, int checkOutStatus) {
        if (checkInStatus == 0 && checkOutStatus == 0) return 0; // 完全正常
        return 1; // 有异常
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDailyResultForUserDateRange(Long userId, LocalDate start, LocalDate end, int result) {
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            BpmAttendanceDailyDO daily = dailyMapper.selectByUserIdAndDate(userId, d);
            if (daily != null) {
                daily.setResult(result);
                dailyMapper.updateById(daily);
            } else {
                BpmAttendanceDailyDO newDaily = BpmAttendanceDailyDO.builder()
                        .userId(userId)
                        .attendanceDate(d)
                        .result(result)
                        .checkInStatus(3)
                        .checkOutStatus(3)
                        .workHours(ZERO)
                        .overtimeHours(ZERO)
                        .outsideCount(0)
                        .confirmed(false)
                        .build();
                dailyMapper.insert(newDaily);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOvertimeForUserDate(Long userId, LocalDate date, BigDecimal addHours) {
        if (addHours == null || addHours.compareTo(ZERO) <= 0) {
            return;
        }
        BpmAttendanceDailyDO daily = dailyMapper.selectByUserIdAndDate(userId, date);
        if (daily != null) {
            BigDecimal cur = daily.getOvertimeHours() != null ? daily.getOvertimeHours() : ZERO;
            daily.setOvertimeHours(cur.add(addHours));
            dailyMapper.updateById(daily);
        } else {
            BpmAttendanceDailyDO newDaily = BpmAttendanceDailyDO.builder()
                    .userId(userId)
                    .attendanceDate(date)
                    .result(0)
                    .checkInStatus(3)
                    .checkOutStatus(3)
                    .workHours(ZERO)
                    .overtimeHours(addHours)
                    .outsideCount(0)
                    .confirmed(false)
                    .build();
            dailyMapper.insert(newDaily);
        }
    }

}
