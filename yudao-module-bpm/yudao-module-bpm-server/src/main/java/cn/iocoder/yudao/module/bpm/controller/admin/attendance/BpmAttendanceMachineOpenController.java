package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachinePushReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachinePushRespVO;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceMachineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 考勤机开放接口（无需登录认证，使用设备序列号+密钥认证）
 *
 * 供实体考勤机设备调用，推送打卡数据和心跳
 */
@Tag(name = "考勤机开放接口")
@RestController
@RequestMapping("/attendance/machine-open")
@Validated
public class BpmAttendanceMachineOpenController {

    @Resource
    private BpmAttendanceMachineService attendanceMachineService;

    @PostMapping("/push")
    @PermitAll
    @Operation(summary = "考勤机推送打卡记录")
    public CommonResult<BpmAttendanceMachinePushRespVO> pushRecords(@Valid @RequestBody BpmAttendanceMachinePushReqVO reqVO) {
        return success(attendanceMachineService.pushRecords(reqVO));
    }

    @PostMapping("/heartbeat")
    @PermitAll
    @Operation(summary = "考勤机心跳上报")
    public CommonResult<Boolean> heartbeat(@RequestParam("serialNumber") String serialNumber,
                                           @RequestParam("deviceSecret") String deviceSecret) {
        attendanceMachineService.heartbeat(serialNumber, deviceSecret);
        return success(true);
    }

}
