package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.*;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.*;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.*;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.crm.api.business.CrmBusinessApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bpm.enums.ErrorCodeConstants.*;

/**
 * 考勤打卡记录 Service 实现
 */
@Service
@Validated
@Slf4j
public class BpmAttendanceRecordServiceImpl implements BpmAttendanceRecordService {

    @Resource
    private BpmAttendanceRecordMapper recordMapper;

    @Resource
    private BpmAttendanceGroupMapper groupMapper;

    @Resource
    private BpmAttendanceShiftMapper shiftMapper;

    @Resource
    private BpmAttendanceLocationMapper locationMapper;

    @Resource
    private BpmAttendanceScheduleMapper scheduleMapper;

    @Resource
    private BpmAttendanceAntiCheatService antiCheatService;

    @Resource
    private BpmAttendanceWifiMapper wifiMapper;

    @Resource
    private BpmAttendanceDailyService attendanceDailyService;

    @Resource
    private AdminUserApi adminUserApi;

    @Autowired(required = false)
    private CrmBusinessApi crmBusinessApi;

    /** 定位结果：0=范围内，1=范围外，2=无法定位 */
    private static final int LOCATION_IN = 0;
    private static final int LOCATION_OUT = 1;
    private static final int LOCATION_NONE = 2;
    /** 打卡状态：0=正常，1=迟到，2=早退 */
    private static final int STATUS_NORMAL = 0;
    private static final int STATUS_LATE = 1;
    private static final int STATUS_EARLY = 2;

    /**
     * 按 memberUserIds / memberDeptIds 查找用户所属考勤组（取第一个匹配的开启状态组）
     * 优化：先按 userId 直接匹配，命中则不再查询部门信息
     */
    private BpmAttendanceGroupDO findGroupForUser(Long userId) {
        List<BpmAttendanceGroupDO> groups = groupMapper.selectList(
                new LambdaQueryWrapperX<BpmAttendanceGroupDO>()
                        .eq(BpmAttendanceGroupDO::getStatus, 0) // 0=开启
                        .orderByAsc(BpmAttendanceGroupDO::getId));
        if (CollUtil.isEmpty(groups)) return null;
        // 第一轮：仅按 userId 匹配，避免不必要的 RPC 调用
        for (BpmAttendanceGroupDO g : groups) {
            if (CollUtil.isNotEmpty(g.getMemberUserIds()) && g.getMemberUserIds().contains(userId)) {
                return g;
            }
        }
        // 第二轮：需要部门信息时才查询用户 API
        Long userDeptId = null;
        try {
            AdminUserRespDTO user = adminUserApi.getUser(userId).getCheckedData();
            if (user != null) userDeptId = user.getDeptId();
        } catch (Exception ignored) {}
        if (userDeptId != null) {
            for (BpmAttendanceGroupDO g : groups) {
                if (CollUtil.isNotEmpty(g.getMemberDeptIds()) && g.getMemberDeptIds().contains(userDeptId)) {
                    return g;
                }
            }
        }
        return null;
    }

    /**
     * 确定考勤日期：夜班跨天时，凌晨的下班打卡归属到前一天。
     * 判断逻辑：如果是下班打卡（type==2），且前一天的排班班次跨过午夜（checkOutTime < checkInTime），
     * 且当前时间在凌晨（< 12:00），则考勤日期为昨天。
     */
    private LocalDate resolveAttendanceDate(Long userId, Long groupId, int type, LocalDateTime now) {
        LocalDate today = now.toLocalDate();
        if (type != 2 || groupId == null) {
            return today;
        }
        // 仅当凌晨（< 12:00）下班时检查是否属于前一天的夜班
        if (now.toLocalTime().isAfter(LocalTime.NOON)) {
            return today;
        }
        LocalDate yesterday = today.minusDays(1);
        BpmAttendanceScheduleDO schedule = scheduleMapper.selectByUserIdAndDate(userId, yesterday);
        if (schedule == null || schedule.getShiftId() == null || schedule.getShiftId() <= 0) {
            return today;
        }
        BpmAttendanceShiftDO shift = shiftMapper.selectById(schedule.getShiftId());
        if (shift == null || shift.getCheckInTime() == null || shift.getCheckOutTime() == null) {
            return today;
        }
        // 班次跨天：下班时间 < 上班时间（如 22:00 - 06:00）
        if (shift.getCheckOutTime().isBefore(shift.getCheckInTime())) {
            return yesterday;
        }
        return today;
    }

    /** 计算两点间距离（米），Haversine 公式 */
    private static double distanceMeters(BigDecimal lat1, BigDecimal lng1, BigDecimal lat2, BigDecimal lng2) {
        if (lat1 == null || lng1 == null || lat2 == null || lng2 == null) return Double.MAX_VALUE;
        double r = 6371000;
        double dLat = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double dLng = Math.toRadians(lng2.doubleValue() - lng1.doubleValue());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1.doubleValue())) * Math.cos(Math.toRadians(lat2.doubleValue()))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    @Override
    public BpmAttendanceTodayRespVO getTodayAttendance(Long userId) {
        LocalDate today = LocalDate.now();
        BpmAttendanceTodayRespVO respVO = new BpmAttendanceTodayRespVO();

        // 1. 查找用户所属考勤组
        BpmAttendanceGroupDO group = findGroupForUser(userId);
        if (group != null) {
            BpmAttendanceTodayRespVO.GroupInfo gi = new BpmAttendanceTodayRespVO.GroupInfo();
            gi.setId(group.getId());
            gi.setName(group.getName());
            gi.setType(group.getType());
            respVO.setGroup(gi);

            // 2. 查找今日排班对应的班次
            BpmAttendanceScheduleDO schedule = scheduleMapper.selectByUserIdAndDate(userId, today);
            Long shiftId = schedule != null ? schedule.getShiftId() : null;
            if (shiftId != null && shiftId > 0) {
                BpmAttendanceShiftDO shift = shiftMapper.selectById(shiftId);
                if (shift != null) {
                    respVO.setShift(buildShiftInfo(shift));
                }
            } else {
                // 没有排班则取考勤组第一个班次
                List<BpmAttendanceShiftDO> shifts = shiftMapper.selectByGroupId(group.getId());
                if (!shifts.isEmpty()) {
                    respVO.setShift(buildShiftInfo(shifts.get(0)));
                }
            }

            // 3. 打卡地点
            List<BpmAttendanceLocationDO> locations = locationMapper.selectByGroupId(group.getId());
            List<BpmAttendanceTodayRespVO.LocationInfo> locationInfos = new ArrayList<>();
            for (BpmAttendanceLocationDO loc : locations) {
                BpmAttendanceTodayRespVO.LocationInfo li = new BpmAttendanceTodayRespVO.LocationInfo();
                li.setName(loc.getName());
                li.setLatitude(loc.getLatitude());
                li.setLongitude(loc.getLongitude());
                li.setRadius(loc.getRadius() != null ? loc.getRadius() : 0);
                locationInfos.add(li);
            }
            respVO.setLocations(locationInfos);

            // 4. 从防作弊配置表读取（而非硬编码）
            BpmAttendanceAntiCheatDO antiCheat = antiCheatService.getAntiCheatByGroupId(group.getId());
            if (antiCheat != null) {
                respVO.setRequirePhoto(Boolean.TRUE.equals(antiCheat.getRequirePhoto()));
                respVO.setDetectMockLocation(Boolean.TRUE.equals(antiCheat.getDetectMockLocation()));
            } else {
                respVO.setRequirePhoto(false);
                respVO.setDetectMockLocation(false);
            }
        } else {
            // 无考勤组时返回安全的空值，避免 App 端 NPE
            respVO.setLocations(Collections.emptyList());
            respVO.setRequirePhoto(false);
            respVO.setDetectMockLocation(false);
        }

        // 5. 今日打卡记录
        List<BpmAttendanceRecordDO> records = recordMapper.selectByUserIdAndDate(userId, today);
        List<BpmAttendanceTodayRespVO.RecordInfo> recordInfos = new ArrayList<>();
        boolean hasCheckIn = false;
        boolean hasCheckOut = false;
        for (BpmAttendanceRecordDO record : records) {
            BpmAttendanceTodayRespVO.RecordInfo ri = new BpmAttendanceTodayRespVO.RecordInfo();
            ri.setType(record.getType());
            ri.setCheckTime(record.getCheckTime());
            ri.setStatus(record.getStatus());
            ri.setLocationResult(record.getLocationResult());
            ri.setAddress(record.getAddress());
            ri.setRemark(record.getRemark());
            recordInfos.add(ri);
            if (record.getType() != null && record.getType() == 1) hasCheckIn = true;
            if (record.getType() != null && record.getType() == 2) hasCheckOut = true;
        }
        respVO.setRecords(recordInfos);

        // 6. 计算下一步动作
        if (!hasCheckIn) {
            respVO.setNextAction("check_in");
        } else if (!hasCheckOut) {
            respVO.setNextAction("check_out");
        } else {
            respVO.setNextAction("done");
        }

        return respVO;
    }

    private BpmAttendanceTodayRespVO.ShiftInfo buildShiftInfo(BpmAttendanceShiftDO shift) {
        BpmAttendanceTodayRespVO.ShiftInfo si = new BpmAttendanceTodayRespVO.ShiftInfo();
        si.setId(shift.getId());
        si.setName(shift.getName());
        si.setCheckInTime(shift.getCheckInTime() != null ? shift.getCheckInTime().toString() : null);
        si.setCheckOutTime(shift.getCheckOutTime() != null ? shift.getCheckOutTime().toString() : null);
        return si;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BpmAttendanceCheckInRespVO checkIn(Long userId, BpmAttendanceCheckInReqVO reqVO) {
        LocalDateTime now = LocalDateTime.now();

        // 1. 查找用户所属考勤组
        BpmAttendanceGroupDO group = findGroupForUser(userId);
        Long groupId = group != null ? group.getId() : null;
        Long shiftId = null;

        // 0. 确定考勤日期（处理夜班跨天：下班打卡时间在凌晨，考勤日期应为前一天）
        LocalDate attendanceDate = resolveAttendanceDate(userId, groupId, reqVO.getType(), now);

        // 1.1 重复打卡校验：上班打卡只允许一次
        if (reqVO.getType() == 1) {
            List<BpmAttendanceRecordDO> existing = recordMapper.selectByUserIdAndDate(userId, attendanceDate);
            boolean alreadyCheckIn = existing.stream().anyMatch(r -> r.getType() != null && r.getType() == 1);
            if (alreadyCheckIn) {
                throw exception(ATTENDANCE_RECORD_DUPLICATE);
            }
        }

        // 1.1.1 外出打卡必须填写备注
        if (reqVO.getType() == 3 && StrUtil.isBlank(reqVO.getRemark())) {
            throw exception(ATTENDANCE_OUTSIDE_REMARK_REQUIRED);
        }

        // 1.2 防作弊校验（从数据库读取考勤组的防作弊配置）
        if (groupId != null) {
            BpmAttendanceAntiCheatDO antiCheat = antiCheatService.getAntiCheatByGroupId(groupId);
            if (antiCheat != null) {
                // 拍照打卡校验
                if (Boolean.TRUE.equals(antiCheat.getRequirePhoto()) && StrUtil.isBlank(reqVO.getPhotoUrl())) {
                    throw exception(ATTENDANCE_PHOTO_REQUIRED);
                }
                // 虚拟定位检测
                if (Boolean.TRUE.equals(antiCheat.getDetectMockLocation())
                        && Boolean.TRUE.equals(reqVO.getMockLocation())) {
                    throw exception(ATTENDANCE_MOCK_LOCATION_DETECTED);
                }
            }
        }

        // 2. 判断定位是否在范围内
        int locationResult = LOCATION_NONE;
        if (reqVO.getLatitude() != null && reqVO.getLongitude() != null && groupId != null) {
            List<BpmAttendanceLocationDO> locations = locationMapper.selectByGroupId(groupId);
            if (!locations.isEmpty()) {
                boolean inRange = false;
                for (BpmAttendanceLocationDO loc : locations) {
                    if (loc.getLatitude() != null && loc.getLongitude() != null) {
                        int radius = loc.getRadius() != null ? loc.getRadius() : 0;
                        double dist = distanceMeters(loc.getLatitude(), loc.getLongitude(),
                                reqVO.getLatitude(), reqVO.getLongitude());
                        if (dist <= radius) {
                            inRange = true;
                            break;
                        }
                    }
                }
                locationResult = inRange ? LOCATION_IN : LOCATION_OUT;
            }
        }

        // 2.1 WiFi 校验：如果考勤组配置了 WiFi，则校验客户端上报的 WiFi MAC 是否匹配
        boolean wifiValid = true;
        if (groupId != null) {
            List<BpmAttendanceWifiDO> wifiList = wifiMapper.selectByGroupId(groupId);
            if (CollUtil.isNotEmpty(wifiList)) {
                if (StrUtil.isNotBlank(reqVO.getWifiMac())) {
                    wifiValid = wifiList.stream()
                            .anyMatch(w -> StrUtil.equalsIgnoreCase(w.getMacAddress(), reqVO.getWifiMac()));
                } else {
                    // 配置了 WiFi 但客户端未上报 MAC，视为不匹配
                    wifiValid = false;
                }
                // WiFi 匹配成功可视为位置合法（弥补 GPS 信号弱的场景）
                if (wifiValid && locationResult != LOCATION_IN) {
                    locationResult = LOCATION_IN;
                }
            }
        }

        // 3. 查找班次，计算打卡状态（正常/迟到/早退）
        int status = STATUS_NORMAL;
        BpmAttendanceShiftDO shift = null;
        if (groupId != null) {
            BpmAttendanceScheduleDO schedule = scheduleMapper.selectByUserIdAndDate(userId, attendanceDate);
            shiftId = schedule != null && schedule.getShiftId() != null ? schedule.getShiftId() : null;
            if (shiftId == null) {
                List<BpmAttendanceShiftDO> shifts = shiftMapper.selectByGroupId(groupId);
                if (!shifts.isEmpty()) shiftId = shifts.get(0).getId();
            }
            if (shiftId != null) {
                shift = shiftMapper.selectById(shiftId);
            }
        }
        if (shift != null) {
            LocalTime checkTime = now.toLocalTime();
            int lateTolerance = shift.getLateMinutes() != null ? shift.getLateMinutes() : 0;
            int earlyTolerance = shift.getEarlyMinutes() != null ? shift.getEarlyMinutes() : 0;

            if (reqVO.getType() == 1) {
                // 上班打卡：超过 checkInTime + 容忍分钟数 算迟到
                LocalTime lateThreshold = shift.getCheckInTime() != null
                        ? shift.getCheckInTime().plusMinutes(lateTolerance) : null;
                if (lateThreshold != null && checkTime.isAfter(lateThreshold)) {
                    status = STATUS_LATE;
                }
                // 打卡时间窗口校验：早于 checkInStart 或晚于 checkInEnd 不允许打卡
                if (shift.getCheckInStart() != null && checkTime.isBefore(shift.getCheckInStart())) {
                    throw exception(ATTENDANCE_NOT_IN_CHECK_TIME);
                }
                if (shift.getCheckInEnd() != null && checkTime.isAfter(shift.getCheckInEnd())) {
                    // 超过截止时间仍记录为迟到，但允许打卡
                    status = STATUS_LATE;
                }
            } else if (reqVO.getType() == 2) {
                // 下班打卡：早于 checkOutTime - 容忍分钟数 算早退
                LocalTime earlyThreshold = shift.getCheckOutTime() != null
                        ? shift.getCheckOutTime().minusMinutes(earlyTolerance) : null;
                if (earlyThreshold != null && checkTime.isBefore(earlyThreshold)) {
                    status = STATUS_EARLY;
                }
                // 下班打卡时间窗口校验
                if (shift.getCheckOutStart() != null && checkTime.isBefore(shift.getCheckOutStart())) {
                    throw exception(ATTENDANCE_NOT_IN_CHECK_TIME);
                }
                if (shift.getCheckOutEnd() != null && checkTime.isAfter(shift.getCheckOutEnd())) {
                    // 超过下班截止时间仍允许打卡，按正常记录
                }
            }
        }

        // 3.1 位置范围外时标记为外勤打卡（status=5）
        if (locationResult == LOCATION_OUT && status == STATUS_NORMAL) {
            status = 5; // 外勤
        }

        // 4. 插入打卡记录
        BpmAttendanceRecordDO record = BpmAttendanceRecordDO.builder()
                .userId(userId)
                .groupId(groupId)
                .shiftId(shiftId)
                .attendanceDate(attendanceDate)
                .type(reqVO.getType())
                .checkTime(now)
                .status(status)
                .latitude(reqVO.getLatitude())
                .longitude(reqVO.getLongitude())
                .address(reqVO.getAddress())
                .locationResult(locationResult)
                .wifiName(reqVO.getWifiName())
                .wifiMac(reqVO.getWifiMac())
                .deviceId(reqVO.getDeviceId())
                .photoUrl(reqVO.getPhotoUrl())
                .remark(reqVO.getRemark())
                .source(0) // 手动打卡
                .build();
        recordMapper.insert(record);

        // 5. 同步当日日汇总（仅当前用户）
        try {
            attendanceDailyService.calculateDailySummaryForUser(userId, attendanceDate);
        } catch (Exception e) {
            log.warn("[checkIn] 同步当日日汇总失败", e);
        }

        // 5.1 人业集成：考勤打卡 → 自动创建商机（仅上班打卡）
        if (reqVO.getType() == 1 && crmBusinessApi != null) {
            try {
                crmBusinessApi.createBusinessFromAttendance(userId, null, reqVO.getAddress());
            } catch (Exception e) {
                log.warn("[checkIn] 自动创建商机失败", e);
            }
        }

        // 6. 构建响应
        BpmAttendanceCheckInRespVO respVO = new BpmAttendanceCheckInRespVO();
        respVO.setId(record.getId());
        respVO.setType(reqVO.getType());
        respVO.setCheckTime(now);
        respVO.setStatus(status);
        respVO.setLocationResult(locationResult);

        String typeLabel = reqVO.getType() == 1 ? "上班" : reqVO.getType() == 2 ? "下班" : "外出";
        respVO.setMessage(typeLabel + "打卡成功");

        return respVO;
    }

    @Override
    public PageResult<BpmAttendanceRecordDO> getMyRecordPage(Long userId, BpmAttendanceRecordPageReqVO reqVO) {
        return recordMapper.selectMyPage(userId, reqVO);
    }

    @Override
    public PageResult<BpmAttendanceRecordDO> getRecordPage(BpmAttendanceRecordPageReqVO reqVO) {
        return recordMapper.selectPage(reqVO);
    }

}
