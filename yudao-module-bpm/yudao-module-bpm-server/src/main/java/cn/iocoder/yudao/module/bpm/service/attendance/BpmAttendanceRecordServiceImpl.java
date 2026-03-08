package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.*;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.*;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.*;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 考勤打卡记录 Service 实现
 */
@Service
@Validated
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
    private BpmAttendanceDailyService attendanceDailyService;

    @Resource
    private AdminUserApi adminUserApi;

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
     */
    private BpmAttendanceGroupDO findGroupForUser(Long userId) {
        List<BpmAttendanceGroupDO> groups = groupMapper.selectList(
                new LambdaQueryWrapperX<BpmAttendanceGroupDO>()
                        .eq(BpmAttendanceGroupDO::getStatus, 0) // 0=开启
                        .orderByAsc(BpmAttendanceGroupDO::getId));
        if (CollUtil.isEmpty(groups)) return null;
        Long userDeptId = null;
        try {
            AdminUserRespDTO user = adminUserApi.getUser(userId).getCheckedData();
            if (user != null) userDeptId = user.getDeptId();
        } catch (Exception ignored) {}
        for (BpmAttendanceGroupDO g : groups) {
            if (CollUtil.isNotEmpty(g.getMemberUserIds()) && g.getMemberUserIds().contains(userId))
                return g;
            if (userDeptId != null && CollUtil.isNotEmpty(g.getMemberDeptIds()) && g.getMemberDeptIds().contains(userDeptId))
                return g;
        }
        return null;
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

        // 1. 查找用户所属考勤组（按 memberUserIds / memberDeptIds 匹配）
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
                    BpmAttendanceTodayRespVO.ShiftInfo si = new BpmAttendanceTodayRespVO.ShiftInfo();
                    si.setId(shift.getId());
                    si.setName(shift.getName());
                    si.setCheckInTime(shift.getCheckInTime() != null ? shift.getCheckInTime().toString() : null);
                    si.setCheckOutTime(shift.getCheckOutTime() != null ? shift.getCheckOutTime().toString() : null);
                    respVO.setShift(si);
                }
            } else {
                // 没有排班则取考勤组第一个班次
                List<BpmAttendanceShiftDO> shifts = shiftMapper.selectByGroupId(group.getId());
                if (!shifts.isEmpty()) {
                    BpmAttendanceShiftDO shift = shifts.get(0);
                    BpmAttendanceTodayRespVO.ShiftInfo si = new BpmAttendanceTodayRespVO.ShiftInfo();
                    si.setId(shift.getId());
                    si.setName(shift.getName());
                    si.setCheckInTime(shift.getCheckInTime() != null ? shift.getCheckInTime().toString() : null);
                    si.setCheckOutTime(shift.getCheckOutTime() != null ? shift.getCheckOutTime().toString() : null);
                    respVO.setShift(si);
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
                li.setRadius(loc.getRadius());
                locationInfos.add(li);
            }
            respVO.setLocations(locationInfos);

            // 防作弊配置（简化：默认值）
            respVO.setRequirePhoto(false);
            respVO.setDetectMockLocation(true);
        }

        // 4. 今日打卡记录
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
            if (record.getType() == 1) hasCheckIn = true;
            if (record.getType() == 2) hasCheckOut = true;
        }
        respVO.setRecords(recordInfos);

        // 5. 计算下一步动作
        if (!hasCheckIn) {
            respVO.setNextAction("check_in");
        } else if (!hasCheckOut) {
            respVO.setNextAction("check_out");
        } else {
            respVO.setNextAction("done");
        }

        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BpmAttendanceCheckInRespVO checkIn(Long userId, BpmAttendanceCheckInReqVO reqVO) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        // 1. 查找用户所属考勤组
        BpmAttendanceGroupDO group = findGroupForUser(userId);
        Long groupId = group != null ? group.getId() : null;
        Long shiftId = null;

        // 2. 判断定位是否在范围内（查询考勤组地点列表，计算距离）
        int locationResult = LOCATION_NONE; // 默认无法定位
        if (reqVO.getLatitude() != null && reqVO.getLongitude() != null && groupId != null) {
            List<BpmAttendanceLocationDO> locations = locationMapper.selectByGroupId(groupId);
            boolean inRange = false;
            for (BpmAttendanceLocationDO loc : locations) {
                if (loc.getLatitude() != null && loc.getLongitude() != null && loc.getRadius() != null) {
                    double dist = distanceMeters(loc.getLatitude(), loc.getLongitude(),
                            reqVO.getLatitude(), reqVO.getLongitude());
                    if (dist <= loc.getRadius()) {
                        inRange = true;
                        break;
                    }
                }
            }
            locationResult = inRange ? LOCATION_IN : LOCATION_OUT;
        }

        // 3. 计算打卡状态（正常/迟到/早退），根据班次时间
        int status = STATUS_NORMAL;
        BpmAttendanceShiftDO shift = null;
        if (groupId != null) {
            BpmAttendanceScheduleDO schedule = scheduleMapper.selectByUserIdAndDate(userId, today);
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
            if (reqVO.getType() == 1) {
                // 上班打卡：晚于 checkInEnd 算迟到
                if (shift.getCheckInEnd() != null && checkTime.isAfter(shift.getCheckInEnd())) {
                    status = STATUS_LATE;
                }
            } else if (reqVO.getType() == 2) {
                // 下班打卡：早于 checkOutStart 算早退
                if (shift.getCheckOutStart() != null && checkTime.isBefore(shift.getCheckOutStart())) {
                    status = STATUS_EARLY;
                }
            }
        }

        // 4. 插入打卡记录
        BpmAttendanceRecordDO record = BpmAttendanceRecordDO.builder()
                .userId(userId)
                .groupId(groupId)
                .shiftId(shiftId)
                .attendanceDate(today)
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

        // 4. 同步当日日汇总，使「我的统计」立即展示今日打卡数据（否则需等次日凌晨定时任务）
        try {
            attendanceDailyService.calculateDailySummary(today);
        } catch (Exception e) {
            // 日汇总失败不影响打卡结果，仅打日志
            org.slf4j.LoggerFactory.getLogger(getClass()).warn("[checkIn] 同步当日日汇总失败", e);
        }

        // 5. 构建响应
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
