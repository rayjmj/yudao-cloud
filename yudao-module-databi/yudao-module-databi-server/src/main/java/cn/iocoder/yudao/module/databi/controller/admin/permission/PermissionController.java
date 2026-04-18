package cn.iocoder.yudao.module.databi.controller.admin.permission;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.permission.vo.ColumnPermissionSaveReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.permission.vo.PermissionSaveReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.permission.vo.RowPermissionSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.permission.ColumnPermissionDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.permission.DatabiPermissionDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.permission.RowPermissionDO;
import cn.iocoder.yudao.module.databi.service.permission.DatabiPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 数据权限")
@RestController("databiPermissionController")
@RequestMapping("/databi/permission")
@Validated
public class PermissionController {

    @Resource
    private DatabiPermissionService permissionService;

    @PostMapping("/save-batch")
    @Operation(summary = "批量保存数据权限")
    @PreAuthorize("@ss.hasPermission('databi:permission:create')")
    public CommonResult<Boolean> saveBatch(@Valid @RequestBody List<PermissionSaveReqVO> reqVOs) {
        permissionService.saveBatch(BeanUtils.toBean(reqVOs, DatabiPermissionDO.class));
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获得数据权限列表")
    @Parameters({
            @Parameter(name = "resourceType", description = "资源类型", required = true, example = "1"),
            @Parameter(name = "resourceId", description = "资源编号", required = true, example = "1024")
    })
    @PreAuthorize("@ss.hasPermission('databi:permission:query')")
    public CommonResult<List<DatabiPermissionDO>> getPermissionList(@RequestParam("resourceType") Integer resourceType,
                                                                     @RequestParam("resourceId") Long resourceId) {
        return success(permissionService.getList(resourceType, resourceId));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除数据权限")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:permission:delete')")
    public CommonResult<Boolean> deletePermission(@RequestParam("id") Long id) {
        permissionService.delete(id);
        return success(true);
    }

    @PostMapping("/row/save-batch")
    @Operation(summary = "批量保存行权限")
    @PreAuthorize("@ss.hasPermission('databi:permission:create')")
    public CommonResult<Boolean> saveRowPermissionBatch(@Valid @RequestBody List<RowPermissionSaveReqVO> reqVOs) {
        permissionService.saveRowPermissionBatch(BeanUtils.toBean(reqVOs, RowPermissionDO.class));
        return success(true);
    }

    @PostMapping("/column/save-batch")
    @Operation(summary = "批量保存列权限")
    @PreAuthorize("@ss.hasPermission('databi:permission:create')")
    public CommonResult<Boolean> saveColumnPermissionBatch(@Valid @RequestBody List<ColumnPermissionSaveReqVO> reqVOs) {
        permissionService.saveColumnPermissionBatch(BeanUtils.toBean(reqVOs, ColumnPermissionDO.class));
        return success(true);
    }

}
