package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceScheduleBatchCreateReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceScheduleListReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceScheduleDO;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 排班管理")
@RestController
@RequestMapping("/attendance/schedule")
@Validated
public class BpmAttendanceScheduleController {

    @Resource
    private BpmAttendanceScheduleService attendanceScheduleService;

    @PostMapping("/batch-create")
    @Operation(summary = "批量创建排班")
    @PreAuthorize("@ss.hasPermission('attendance:schedule:create')")
    public CommonResult<Boolean> batchCreateSchedule(@Valid @RequestBody List<BpmAttendanceScheduleBatchCreateReqVO> reqVOs) {
        attendanceScheduleService.batchCreateSchedule(reqVOs);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除排班")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('attendance:schedule:delete')")
    public CommonResult<Boolean> deleteSchedule(@RequestParam("id") Long id) {
        attendanceScheduleService.deleteSchedule(id);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获取排班列表")
    @PreAuthorize("@ss.hasPermission('attendance:schedule:query')")
    public CommonResult<List<BpmAttendanceScheduleDO>> getScheduleList(@Valid BpmAttendanceScheduleListReqVO reqVO) {
        return success(attendanceScheduleService.getScheduleList(
                reqVO.getGroupId(), reqVO.getStartDate(), reqVO.getEndDate()));
    }

}
