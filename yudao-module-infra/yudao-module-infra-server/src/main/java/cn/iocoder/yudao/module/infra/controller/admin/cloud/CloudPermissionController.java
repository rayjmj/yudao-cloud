package cn.iocoder.yudao.module.infra.controller.admin.cloud;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.permission.CloudFolderPermissionRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.permission.CloudFolderPermissionSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderPermissionDO;
import cn.iocoder.yudao.module.infra.service.cloud.CloudPermissionService;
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

@Tag(name = "管理后台 - 云盘文件夹权限")
@RestController
@RequestMapping("/infra/cloud/permission")
@Validated
public class CloudPermissionController {

    @Resource
    private CloudPermissionService cloudPermissionService;

    @PostMapping("/create")
    @Operation(summary = "创建权限配置")
    @PreAuthorize("@ss.hasPermission('infra:cloud:permission:create')")
    public CommonResult<Long> createPermission(@Valid @RequestBody CloudFolderPermissionSaveReqVO createReqVO) {
        return success(cloudPermissionService.createPermission(createReqVO));
    }

    @PostMapping("/create-list")
    @Operation(summary = "批量创建权限配置")
    @PreAuthorize("@ss.hasPermission('infra:cloud:permission:create')")
    public CommonResult<List<Long>> createPermissionList(@Valid @RequestBody List<CloudFolderPermissionSaveReqVO> createReqVOs) {
        return success(cloudPermissionService.createPermissionList(createReqVOs));
    }

    @PutMapping("/update")
    @Operation(summary = "更新权限配置")
    @PreAuthorize("@ss.hasPermission('infra:cloud:permission:update')")
    public CommonResult<Boolean> updatePermission(@Valid @RequestBody CloudFolderPermissionSaveReqVO updateReqVO) {
        cloudPermissionService.updatePermission(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除权限配置")
    @Parameter(name = "id", description = "权限编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:permission:delete')")
    public CommonResult<Boolean> deletePermission(@RequestParam("id") Long id) {
        cloudPermissionService.deletePermission(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除权限配置")
    @Parameter(name = "ids", description = "权限编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:permission:delete')")
    public CommonResult<Boolean> deletePermissionList(@RequestParam("ids") List<Long> ids) {
        cloudPermissionService.deletePermissionList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取权限配置")
    @Parameter(name = "id", description = "权限编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:permission:query')")
    public CommonResult<CloudFolderPermissionRespVO> getPermission(@RequestParam("id") Long id) {
        CloudFolderPermissionDO permission = cloudPermissionService.getPermission(id);
        return success(BeanUtils.toBean(permission, CloudFolderPermissionRespVO.class));
    }

    @GetMapping("/list-by-folder")
    @Operation(summary = "获取文件夹的权限配置列表")
    @Parameter(name = "folderId", description = "文件夹ID", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:permission:query')")
    public CommonResult<List<CloudFolderPermissionRespVO>> getPermissionsByFolder(@RequestParam("folderId") Long folderId) {
        List<CloudFolderPermissionDO> permissions = cloudPermissionService.getPermissionsByFolder(folderId);
        return success(BeanUtils.toBean(permissions, CloudFolderPermissionRespVO.class));
    }

}
