package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.*;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.*;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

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

    @Override
    public BpmAttendanceTodayRespVO getTodayAttendance(Long userId) {
        LocalDate today = LocalDate.now();
        BpmAttendanceTodayRespVO respVO = new BpmAttendanceTodayRespVO();

        // 1. 查找用户所属考勤组（简化：取第一个匹配的）
        // TODO: 完善按 memberUserIds / memberDeptIds 匹配逻辑
        List<BpmAttendanceGroupDO> groups = groupMapper.selectList();
        BpmAttendanceGroupDO group = groups.isEmpty() ? null : groups.get(0);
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

        // 1. 判断定位是否在范围内
        int locationResult = 2; // 默认无法定位
        // TODO: 查询考勤组的地点列表，计算距离
        if (reqVO.getLatitude() != null && reqVO.getLongitude() != null) {
            locationResult = 1; // 默认范围外，需根据实际地点计算
        }

        // 2. 计算打卡状态（正常/迟到/早退）
        int status = 0; // 默认正常
        // TODO: 根据班次时间计算迟到/早退

        // 3. 插入打卡记录
        BpmAttendanceRecordDO record = BpmAttendanceRecordDO.builder()
                .userId(userId)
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
