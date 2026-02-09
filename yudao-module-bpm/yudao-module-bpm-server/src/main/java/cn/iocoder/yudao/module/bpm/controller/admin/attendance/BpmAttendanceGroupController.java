package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceGroupPageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceGroupSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceGroupDO;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceGroupService;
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

@Tag(name = "管理后台 - 考勤组管理")
@RestController
@RequestMapping("/attendance/group")
@Validated
public class BpmAttendanceGroupController {

    @Resource
    private BpmAttendanceGroupService attendanceGroupService;

    @PostMapping("/create")
    @Operation(summary = "创建考勤组")
    @PreAuthorize("@ss.hasPermission('attendance:group:create')")
    public CommonResult<Long> createGroup(@Valid @RequestBody BpmAttendanceGroupSaveReqVO reqVO) {
        return success(attendanceGroupService.createGroup(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新考勤组")
    @PreAuthorize("@ss.hasPermission('attendance:group:update')")
    public CommonResult<Boolean> updateGroup(@Valid @RequestBody BpmAttendanceGroupSaveReqVO reqVO) {
        attendanceGroupService.updateGroup(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除考勤组")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('attendance:group:delete')")
    public CommonResult<Boolean> deleteGroup(@RequestParam("id") Long id) {
        attendanceGroupService.deleteGroup(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取考勤组详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('attendance:group:query')")
    public CommonResult<BpmAttendanceGroupDO> getGroup(@RequestParam("id") Long id) {
        return success(attendanceGroupService.getGroup(id));
    }

    @GetMapping("/page")
    @Operation(summary = "考勤组分页查询")
    @PreAuthorize("@ss.hasPermission('attendance:group:query')")
    public CommonResult<PageResult<BpmAttendanceGroupDO>> getGroupPage(@Valid BpmAttendanceGroupPageReqVO reqVO) {
        return success(attendanceGroupService.getGroupPage(reqVO));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "考勤组精简列表（下拉选择用）")
    public CommonResult<List<BpmAttendanceGroupDO>> getGroupSimpleList() {
        return success(attendanceGroupService.getGroupSimpleList());
    }

}
