package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceLocationSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceLocationDO;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceLocationService;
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

@Tag(name = "管理后台 - 打卡地点管理")
@RestController
@RequestMapping("/attendance/location")
@Validated
public class BpmAttendanceLocationController {

    @Resource
    private BpmAttendanceLocationService attendanceLocationService;

    @PostMapping("/create")
    @Operation(summary = "创建打卡地点")
    @PreAuthorize("@ss.hasPermission('attendance:location:create')")
    public CommonResult<Long> createLocation(@Valid @RequestBody BpmAttendanceLocationSaveReqVO reqVO) {
        return success(attendanceLocationService.createLocation(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新打卡地点")
    @PreAuthorize("@ss.hasPermission('attendance:location:update')")
    public CommonResult<Boolean> updateLocation(@Valid @RequestBody BpmAttendanceLocationSaveReqVO reqVO) {
        attendanceLocationService.updateLocation(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除打卡地点")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('attendance:location:delete')")
    public CommonResult<Boolean> deleteLocation(@RequestParam("id") Long id) {
        attendanceLocationService.deleteLocation(id);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获取考勤组下的地点列表")
    @Parameter(name = "groupId", description = "考勤组 ID", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('attendance:location:query')")
    public CommonResult<List<BpmAttendanceLocationDO>> getLocationList(@RequestParam("groupId") Long groupId) {
        return success(attendanceLocationService.getLocationListByGroupId(groupId));
    }

}
