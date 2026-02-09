package cn.iocoder.yudao.module.infra.controller.admin.cloud;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudRecycleItemRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudRecycleReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudRecycleRestoreReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFileDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderDO;
import cn.iocoder.yudao.module.infra.enums.CloudResourceTypeEnum;
import cn.iocoder.yudao.module.infra.enums.CloudSpaceTypeEnum;
import cn.iocoder.yudao.module.infra.service.cloud.CloudFileService;
import cn.iocoder.yudao.module.infra.service.cloud.CloudFolderService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 云盘回收站")
@RestController
@RequestMapping("/infra/cloud/recycle")
@Validated
public class CloudRecycleController {

    @Resource
    private CloudFolderService cloudFolderService;

    @Resource
    private CloudFileService cloudFileService;

    @Resource
    private AdminUserApi adminUserApi;

    // 用户名缓存
    private final Map<Long, String> userNameCache = new HashMap<>();

    /**
     * 获取当前用户的部门ID
     */
    private Long getCurrentUserDeptId() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return null;
        }
        AdminUserRespDTO user = adminUserApi.getUser(userId).getCheckedData();
        return user != null ? user.getDeptId() : null;
    }

    /**
     * 根据空间类型获取实际使用的部门ID
     */
    private Long getEffectiveDeptId(Integer spaceType, Long deptIdParam) {
        if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType)) {
            // 如果前端传了 deptId（管理员选择了特定部门），使用前端传的值
            return deptIdParam != null ? deptIdParam : getCurrentUserDeptId();
        }
        return null;
    }

    /**
     * 获取用户名称（带缓存）
     */
    private String getUserName(Long userId) {
        if (userId == null) {
            return null;
        }
        return userNameCache.computeIfAbsent(userId, id -> {
            AdminUserRespDTO user = adminUserApi.getUser(id).getCheckedData();
            return user != null ? user.getNickname() : null;
        });
    }

    @GetMapping("/list")
    @Operation(summary = "获取回收站列表")
    @PreAuthorize("@ss.hasPermission('infra:cloud:recycle:query')")
    public CommonResult<List<CloudRecycleItemRespVO>> getRecycleList(@Valid CloudRecycleReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long effectiveDeptId = getEffectiveDeptId(reqVO.getSpaceType(), reqVO.getDeptId());
        
        // 根据空间类型决定查询参数
        Long queryUserId = CloudSpaceTypeEnum.PERSONAL.getType().equals(reqVO.getSpaceType()) ? userId : null;
        Long queryDeptId = CloudSpaceTypeEnum.DEPARTMENT.getType().equals(reqVO.getSpaceType()) ? effectiveDeptId : null;
        
        List<CloudRecycleItemRespVO> result = new ArrayList<>();

        // 获取回收站文件夹
        List<CloudFolderDO> folders = cloudFolderService.getRecycleFolders(reqVO.getSpaceType(), queryUserId, queryDeptId);
        for (CloudFolderDO folder : folders) {
            CloudRecycleItemRespVO item = new CloudRecycleItemRespVO();
            item.setId(folder.getId());
            item.setResourceType(CloudResourceTypeEnum.FOLDER.getType());
            item.setResourceId(folder.getId());
            item.setResourceName(folder.getName());
            item.setOriginalPath(folder.getPath());
            item.setSize(null); // 文件夹不显示大小
            item.setDeletedTime(folder.getDeletedTime());
            item.setDeletedBy(folder.getUserId());
            item.setDeletedByName(getUserName(folder.getUserId()));
            item.setSpaceType(folder.getSpaceType());
            item.setDeptId(folder.getDeptId());
            result.add(item);
        }

        // 获取回收站文件
        List<CloudFileDO> files = cloudFileService.getRecycleFiles(reqVO.getSpaceType(), queryUserId, queryDeptId);
        for (CloudFileDO file : files) {
            CloudRecycleItemRespVO item = new CloudRecycleItemRespVO();
            item.setId(file.getId());
            item.setResourceType(CloudResourceTypeEnum.FILE.getType());
            item.setResourceId(file.getId());
            item.setResourceName(file.getName());
            item.setOriginalPath(file.getPath());
            item.setSize(file.getSize());
            item.setDeletedTime(file.getDeletedTime());
            item.setDeletedBy(file.getUserId());
            item.setDeletedByName(getUserName(file.getUserId()));
            item.setSpaceType(file.getSpaceType());
            item.setDeptId(file.getDeptId());
            result.add(item);
        }

        // 按删除时间倒序排序
        result.sort((a, b) -> {
            if (a.getDeletedTime() == null) return 1;
            if (b.getDeletedTime() == null) return -1;
            return b.getDeletedTime().compareTo(a.getDeletedTime());
        });

        return success(result);
    }

    @PutMapping("/restore")
    @Operation(summary = "恢复项目")
    @PreAuthorize("@ss.hasPermission('infra:cloud:recycle:restore')")
    public CommonResult<Boolean> restoreItems(@Valid @RequestBody CloudRecycleRestoreReqVO reqVO) {
        if (CloudResourceTypeEnum.FOLDER.getType().equals(reqVO.getResourceType())) {
            cloudFolderService.restoreFolderList(reqVO.getResourceIds());
        } else {
            cloudFileService.restoreFileList(reqVO.getResourceIds());
        }
        return success(true);
    }

    @DeleteMapping("/permanent-delete")
    @Operation(summary = "彻底删除项目")
    @PreAuthorize("@ss.hasPermission('infra:cloud:recycle:delete')")
    public CommonResult<Boolean> permanentDeleteItems(@Valid @RequestBody CloudRecycleRestoreReqVO reqVO) {
        if (CloudResourceTypeEnum.FOLDER.getType().equals(reqVO.getResourceType())) {
            cloudFolderService.permanentDeleteFolderList(reqVO.getResourceIds());
        } else {
            cloudFileService.permanentDeleteFileList(reqVO.getResourceIds());
        }
        return success(true);
    }

    @DeleteMapping("/clear")
    @Operation(summary = "清空回收站")
    @Parameters({
            @Parameter(name = "spaceType", description = "空间类型", required = true),
            @Parameter(name = "deptId", description = "部门ID（部门空间时使用）")
    })
    @PreAuthorize("@ss.hasPermission('infra:cloud:recycle:clear')")
    public CommonResult<Boolean> clearRecycleBin(
            @RequestParam("spaceType") Integer spaceType,
            @RequestParam(value = "deptId", required = false) Long deptId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long effectiveDeptId = getEffectiveDeptId(spaceType, deptId);
        
        // 根据空间类型决定查询参数
        Long queryUserId = CloudSpaceTypeEnum.PERSONAL.getType().equals(spaceType) ? userId : null;
        Long queryDeptId = CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType) ? effectiveDeptId : null;
        
        // 清空文件夹
        cloudFolderService.clearRecycleBin(spaceType, queryUserId, queryDeptId);
        
        // 清空文件
        List<CloudFileDO> files = cloudFileService.getRecycleFiles(spaceType, queryUserId, queryDeptId);
        List<Long> fileIds = files.stream().map(CloudFileDO::getId).toList();
        if (!fileIds.isEmpty()) {
            cloudFileService.permanentDeleteFileList(fileIds);
        }
        
        return success(true);
    }

}
