package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachinePageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMachineSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceMachineDO;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceMachineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 考勤机管理")
@RestController
@RequestMapping("/attendance/machine")
@Validated
public class BpmAttendanceMachineController {

    @Resource
    private BpmAttendanceMachineService attendanceMachineService;

    @PostMapping("/create")
    @Operation(summary = "创建考勤机")
    @PreAuthorize("@ss.hasPermission('attendance:machine:create')")
    public CommonResult<Long> createMachine(@Valid @RequestBody BpmAttendanceMachineSaveReqVO reqVO) {
        return success(attendanceMachineService.createMachine(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新考勤机")
    @PreAuthorize("@ss.hasPermission('attendance:machine:update')")
    public CommonResult<Boolean> updateMachine(@Valid @RequestBody BpmAttendanceMachineSaveReqVO reqVO) {
        attendanceMachineService.updateMachine(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除考勤机")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('attendance:machine:delete')")
    public CommonResult<Boolean> deleteMachine(@RequestParam("id") Long id) {
        attendanceMachineService.deleteMachine(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取考勤机详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('attendance:machine:query')")
    public CommonResult<BpmAttendanceMachineDO> getMachine(@RequestParam("id") Long id) {
        return success(attendanceMachineService.getMachine(id));
    }

    @GetMapping("/page")
    @Operation(summary = "考勤机分页查询")
    @PreAuthorize("@ss.hasPermission('attendance:machine:query')")
    public CommonResult<PageResult<BpmAttendanceMachineDO>> getMachinePage(@Valid BpmAttendanceMachinePageReqVO reqVO) {
        return success(attendanceMachineService.getMachinePage(reqVO));
    }

}
