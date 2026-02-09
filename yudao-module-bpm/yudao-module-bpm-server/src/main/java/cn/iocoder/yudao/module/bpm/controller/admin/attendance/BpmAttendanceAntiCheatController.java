package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceAntiCheatSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceAntiCheatDO;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceAntiCheatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 防作弊配置")
@RestController
@RequestMapping("/attendance/anti-cheat")
@Validated
public class BpmAttendanceAntiCheatController {

    @Resource
    private BpmAttendanceAntiCheatService attendanceAntiCheatService;

    @GetMapping("/get")
    @Operation(summary = "获取考勤组的防作弊配置")
    @Parameter(name = "groupId", description = "考勤组 ID", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('attendance:anti-cheat:query')")
    public CommonResult<BpmAttendanceAntiCheatDO> getAntiCheat(@RequestParam("groupId") Long groupId) {
        return success(attendanceAntiCheatService.getAntiCheatByGroupId(groupId));
    }

    @PutMapping("/update")
    @Operation(summary = "更新防作弊配置")
    @PreAuthorize("@ss.hasPermission('attendance:anti-cheat:update')")
    public CommonResult<Boolean> updateAntiCheat(@Valid @RequestBody BpmAttendanceAntiCheatSaveReqVO reqVO) {
        attendanceAntiCheatService.updateAntiCheat(reqVO);
        return success(true);
    }

}
