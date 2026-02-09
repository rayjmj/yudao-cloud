package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceShiftSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceShiftDO;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceShiftService;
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

@Tag(name = "管理后台 - 班次管理")
@RestController
@RequestMapping("/attendance/shift")
@Validated
public class BpmAttendanceShiftController {

    @Resource
    private BpmAttendanceShiftService attendanceShiftService;

    @PostMapping("/create")
    @Operation(summary = "创建班次")
    @PreAuthorize("@ss.hasPermission('attendance:shift:create')")
    public CommonResult<Long> createShift(@Valid @RequestBody BpmAttendanceShiftSaveReqVO reqVO) {
        return success(attendanceShiftService.createShift(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新班次")
    @PreAuthorize("@ss.hasPermission('attendance:shift:update')")
    public CommonResult<Boolean> updateShift(@Valid @RequestBody BpmAttendanceShiftSaveReqVO reqVO) {
        attendanceShiftService.updateShift(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除班次")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('attendance:shift:delete')")
    public CommonResult<Boolean> deleteShift(@RequestParam("id") Long id) {
        attendanceShiftService.deleteShift(id);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获取考勤组下的班次列表")
    @Parameter(name = "groupId", description = "考勤组 ID", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('attendance:shift:query')")
    public CommonResult<List<BpmAttendanceShiftDO>> getShiftList(@RequestParam("groupId") Long groupId) {
        return success(attendanceShiftService.getShiftListByGroupId(groupId));
    }

}
