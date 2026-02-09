package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceDailyDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceRecordDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceDailyMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceRecordMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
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

    /**
     * 上班基准时间（默认 09:00）
     * TODO: 后续从班次表 / 考勤组配置中读取
     */
    private static final LocalTime DEFAULT_CHECK_IN_TIME = LocalTime.of(9, 0);

    /**
     * 下班基准时间（默认 18:00）
     * TODO: 后续从班次表 / 考勤组配置中读取
     */
    private static final LocalTime DEFAULT_CHECK_OUT_TIME = LocalTime.of(18, 0);

    @Override
    public int calculateDailySummary(LocalDate date) {
        // 1. 查询该日期所有打卡记录
        List<BpmAttendanceRecordDO> allRecords = attendanceRecordMapper.selectList(
                new LambdaQueryWrapper<BpmAttendanceRecordDO>()
                        .eq(BpmAttendanceRecordDO::getAttendanceDate, date)
                        .orderByAsc(BpmAttendanceRecordDO::getCheckTime)
        );

        if (allRecords.isEmpty()) {
            log.info("[calculateDailySummary] {} 无打卡记录", date);
            return 0;
        }

        // 2. 按员工分组
        Map<Long, List<BpmAttendanceRecordDO>> userRecordsMap = allRecords.stream()
                .collect(Collectors.groupingBy(BpmAttendanceRecordDO::getUserId));

        int processedCount = 0;

        // 3. 逐个员工计算汇总
        for (Map.Entry<Long, List<BpmAttendanceRecordDO>> entry : userRecordsMap.entrySet()) {
            Long userId = entry.getKey();
            List<BpmAttendanceRecordDO> records = entry.getValue();

            try {
                processUserDaily(userId, date, records);
                processedCount++;
            } catch (Exception e) {
                log.error("[calculateDailySummary] 处理员工 {} 的 {} 汇总失败", userId, date, e);
            }
        }

        return processedCount;
    }

    /**
     * 处理单个员工单天的考勤汇总
     */
    private void processUserDaily(Long userId, LocalDate date, List<BpmAttendanceRecordDO> records) {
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
        int checkInStatus = calculateCheckInStatus(checkInTime, date);

        // 计算签退状态
        LocalDateTime checkOutTime = checkOutRecord != null ? checkOutRecord.getCheckTime() : null;
        int checkOutStatus = calculateCheckOutStatus(checkOutTime, date);

        // 计算工作时长
        BigDecimal workHours = calculateWorkHours(checkInTime, checkOutTime);

        // 计算加班时长
        BigDecimal overtimeHours = calculateOvertimeHours(checkOutTime, date);

        // 计算当日结果
        int result = calculateDayResult(checkInStatus, checkOutStatus);

        // 考勤组 ID（从第一条记录取）
        Long groupId = records.get(0).getGroupId();

        // 查询是否已有记录（重复计算时更新，不重复插入）
        BpmAttendanceDailyDO existing = dailyMapper.selectByUserIdAndDate(userId, date);

        if (existing != null) {
            // 更新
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
            // 新增
            BpmAttendanceDailyDO daily = BpmAttendanceDailyDO.builder()
                    .userId(userId)
                    .groupId(groupId)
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
    private int calculateCheckInStatus(LocalDateTime checkInTime, LocalDate date) {
        if (checkInTime == null) return 3; // 缺卡
        LocalDateTime standardTime = LocalDateTime.of(date, DEFAULT_CHECK_IN_TIME);
        if (checkInTime.isAfter(standardTime)) return 1; // 迟到
        return 0; // 正常
    }

    /**
     * 计算签退状态
     * 0=正常，2=早退，3=缺卡
     */
    private int calculateCheckOutStatus(LocalDateTime checkOutTime, LocalDate date) {
        if (checkOutTime == null) return 3; // 缺卡
        LocalDateTime standardTime = LocalDateTime.of(date, DEFAULT_CHECK_OUT_TIME);
        if (checkOutTime.isBefore(standardTime)) return 2; // 早退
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
     * 计算加班时长
     */
    private BigDecimal calculateOvertimeHours(LocalDateTime checkOutTime, LocalDate date) {
        if (checkOutTime == null) return BigDecimal.ZERO;
        LocalDateTime standardOut = LocalDateTime.of(date, DEFAULT_CHECK_OUT_TIME);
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
