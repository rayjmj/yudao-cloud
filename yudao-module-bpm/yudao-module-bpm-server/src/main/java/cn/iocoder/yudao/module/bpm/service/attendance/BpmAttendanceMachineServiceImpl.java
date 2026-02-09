package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachinePageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachinePushReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachinePushRespVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachineSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceMachineDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceRecordDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceMachineMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceRecordMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bpm.enums.ErrorCodeConstants.*;

/**
 * 考勤机管理 Service 实现
 */
@Service
@Validated
public class BpmAttendanceMachineServiceImpl implements BpmAttendanceMachineService {

    @Resource
    private BpmAttendanceMachineMapper machineMapper;

    @Resource
    private BpmAttendanceRecordMapper attendanceRecordMapper;

    @Override
    public Long createMachine(BpmAttendanceMachineSaveReqVO reqVO) {
        // 校验序列号唯一
        BpmAttendanceMachineDO existing = machineMapper.selectBySerialNumber(reqVO.getSerialNumber());
        if (existing != null) {
            throw exception(ATTENDANCE_MACHINE_SN_DUPLICATE);
        }
        BpmAttendanceMachineDO machine = BeanUtils.toBean(reqVO, BpmAttendanceMachineDO.class);
        // 自动生成设备密钥
        machine.setDeviceSecret(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        machine.setStatus(1); // 初始离线
        machineMapper.insert(machine);
        return machine.getId();
    }

    @Override
    public void updateMachine(BpmAttendanceMachineSaveReqVO reqVO) {
        // 校验存在
        validateMachineExists(reqVO.getId());
        BpmAttendanceMachineDO machine = BeanUtils.toBean(reqVO, BpmAttendanceMachineDO.class);
        machineMapper.updateById(machine);
    }

    @Override
    public void deleteMachine(Long id) {
        validateMachineExists(id);
        machineMapper.deleteById(id);
    }

    @Override
    public BpmAttendanceMachineDO getMachine(Long id) {
        return machineMapper.selectById(id);
    }

    @Override
    public PageResult<BpmAttendanceMachineDO> getMachinePage(BpmAttendanceMachinePageReqVO reqVO) {
        return machineMapper.selectPage(reqVO);
    }

    @Override
    public void heartbeat(String serialNumber, String deviceSecret) {
        BpmAttendanceMachineDO machine = validateMachineAuth(serialNumber, deviceSecret);
        // 更新心跳时间和在线状态
        BpmAttendanceMachineDO update = new BpmAttendanceMachineDO();
        update.setId(machine.getId());
        update.setLastHeartbeatTime(LocalDateTime.now());
        update.setStatus(0); // 在线
        machineMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BpmAttendanceMachinePushRespVO pushRecords(BpmAttendanceMachinePushReqVO reqVO) {
        // 1. 验证设备身份
        BpmAttendanceMachineDO machine = validateMachineAuth(reqVO.getSerialNumber(), reqVO.getDeviceSecret());

        // 2. 逐条处理打卡记录
        int successCount = 0;
        int failCount = 0;
        DateTimeFormatter dtf = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        for (BpmAttendanceMachinePushReqVO.PunchRecord punch : reqVO.getRecords()) {
            try {
                LocalDateTime checkTime = LocalDateTime.parse(punch.getCheckTime(), dtf);
                LocalDate attendanceDate = checkTime.toLocalDate();

                // 自动判断打卡类型（如设备未传）：12:00 之前为上班，之后为下班
                Integer type = punch.getType();
                if (type == null) {
                    type = checkTime.getHour() < 12 ? 1 : 2;
                }

                BpmAttendanceRecordDO record = BpmAttendanceRecordDO.builder()
                        .userId(punch.getUserId())
                        .groupId(machine.getGroupId())
                        .attendanceDate(attendanceDate)
                        .type(type)
                        .checkTime(checkTime)
                        .status(0) // 默认正常，后续由日统计任务重新计算
                        .latitude(machine.getLatitude())
                        .longitude(machine.getLongitude())
                        .address(machine.getLocation())
                        .locationResult(0) // 考勤机地点固定，视为范围内
                        .deviceId(machine.getSerialNumber())
                        .photoUrl(punch.getPhotoUrl())
                        .remark("考勤机[" + machine.getName() + "]打卡"
                                + (punch.getVerifyMode() != null ? "，识别方式：" + getVerifyModeLabel(punch.getVerifyMode()) : ""))
                        .source(1) // 1=考勤机
                        .build();
                attendanceRecordMapper.insert(record);
                successCount++;
            } catch (Exception e) {
                failCount++;
            }
        }

        // 3. 更新设备心跳
        BpmAttendanceMachineDO update = new BpmAttendanceMachineDO();
        update.setId(machine.getId());
        update.setLastHeartbeatTime(LocalDateTime.now());
        update.setStatus(0); // 在线
        machineMapper.updateById(update);

        // 4. 构建响应
        BpmAttendanceMachinePushRespVO resp = new BpmAttendanceMachinePushRespVO();
        resp.setSuccessCount(successCount);
        resp.setFailCount(failCount);
        resp.setMessage(String.format("成功 %d 条，失败 %d 条", successCount, failCount));
        return resp;
    }

    // ========== 内部方法 ==========

    private void validateMachineExists(Long id) {
        if (machineMapper.selectById(id) == null) {
            throw exception(ATTENDANCE_MACHINE_NOT_EXISTS);
        }
    }

    /**
     * 验证设备身份（序列号 + 密钥）
     */
    private BpmAttendanceMachineDO validateMachineAuth(String serialNumber, String deviceSecret) {
        BpmAttendanceMachineDO machine = machineMapper.selectBySerialNumber(serialNumber);
        if (machine == null) {
            throw exception(ATTENDANCE_MACHINE_NOT_EXISTS);
        }
        if (!machine.getDeviceSecret().equals(deviceSecret)) {
            throw exception(ATTENDANCE_MACHINE_AUTH_FAIL);
        }
        return machine;
    }

    private String getVerifyModeLabel(Integer verifyMode) {
        if (verifyMode == null) return "未知";
        switch (verifyMode) {
            case 1: return "指纹";
            case 2: return "人脸";
            case 3: return "刷卡";
            default: return "其他";
        }
    }

}
