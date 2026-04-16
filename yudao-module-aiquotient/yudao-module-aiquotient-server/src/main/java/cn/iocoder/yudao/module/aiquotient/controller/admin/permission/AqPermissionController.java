package cn.iocoder.yudao.module.aiquotient.controller.admin.permission;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.permission.vo.AqPermissionPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.permission.vo.AqPermissionRespVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.permission.vo.AqPermissionSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.permission.AqPermissionDO;
import cn.iocoder.yudao.module.aiquotient.service.permission.AqPermissionService;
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

@Tag(name = "管理后台 - 智能问数权限规则")
@RestController
@RequestMapping("/aiquotient/permission")
@Validated
public class AqPermissionController {

    @Resource
    private AqPermissionService permissionService;

    @PostMapping("/create")
    @Operation(summary = "创建权限规则")
    @PreAuthorize("@ss.hasPermission('ai:aq-permission:create')")
    public CommonResult<Long> createPermission(@Valid @RequestBody AqPermissionSaveReqVO createReqVO) {
        return success(permissionService.createPermission(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新权限规则")
    @PreAuthorize("@ss.hasPermission('ai:aq-permission:update')")
    public CommonResult<Boolean> updatePermission(@Valid @RequestBody AqPermissionSaveReqVO updateReqVO) {
        permissionService.updatePermission(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除权限规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-permission:delete')")
    public CommonResult<Boolean> deletePermission(@RequestParam("id") Long id) {
        permissionService.deletePermission(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得权限规则")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ai:aq-permission:query')")
    public CommonResult<AqPermissionRespVO> getPermission(@RequestParam("id") Long id) {
        AqPermissionDO permission = permissionService.getPermission(id);
        return success(BeanUtils.toBean(permission, AqPermissionRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得权限规则分页")
    @PreAuthorize("@ss.hasPermission('ai:aq-permission:query')")
    public CommonResult<PageResult<AqPermissionRespVO>> getPermissionPage(@Valid AqPermissionPageReqVO pageReqVO) {
        PageResult<AqPermissionDO> pageResult = permissionService.getPermissionPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AqPermissionRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得数据源的权限规则列表")
    @Parameter(name = "datasourceId", description = "数据源编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-permission:query')")
    public CommonResult<List<AqPermissionRespVO>> getPermissionListByDatasourceId(
            @RequestParam("datasourceId") Long datasourceId) {
        List<AqPermissionDO> list = permissionService.getPermissionListByDatasourceId(datasourceId);
        return success(BeanUtils.toBean(list, AqPermissionRespVO.class));
    }

}
