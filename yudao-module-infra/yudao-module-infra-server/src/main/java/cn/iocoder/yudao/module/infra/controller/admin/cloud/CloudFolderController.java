package cn.iocoder.yudao.module.infra.controller.admin.cloud;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudFileRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudListReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder.CloudFolderBatchDeleteReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder.CloudFolderContentRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder.CloudFolderPermissionUpdateReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder.CloudFolderRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder.CloudFolderSaveReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder.CloudFolderTreeRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFileDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderDO;
import cn.iocoder.yudao.module.infra.enums.CloudSpaceTypeEnum;
import cn.iocoder.yudao.module.infra.service.cloud.CloudFileService;
import cn.iocoder.yudao.module.infra.service.cloud.CloudFolderService;
import cn.iocoder.yudao.module.infra.service.cloud.CloudPermissionService;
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
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 云盘文件夹")
@RestController
@RequestMapping("/infra/cloud/folder")
@Validated
public class CloudFolderController {

    @Resource
    private CloudFolderService cloudFolderService;

    @Resource
    private CloudFileService cloudFileService;

    @Resource
    private CloudPermissionService cloudPermissionService;

    @Resource
    private AdminUserApi adminUserApi;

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
     * - 个人空间：不需要部门ID
     * - 部门空间：优先使用前端传入的deptId（管理员切换部门），否则使用用户所属部门
     * - 企业空间：不需要部门ID
     */
    private Long getEffectiveDeptId(Integer spaceType, Long deptIdParam) {
        if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType)) {
            // 如果前端传了 deptId（管理员选择了特定部门），使用前端传的值
            // 否则使用用户所属部门
            return deptIdParam != null ? deptIdParam : getCurrentUserDeptId();
        }
        return null;
    }

    @GetMapping("/content")
    @Operation(summary = "获取文件夹内容（包含子文件夹和文件）")
    @Parameters({
            @Parameter(name = "folderId", description = "文件夹ID"),
            @Parameter(name = "spaceType", description = "空间类型", required = true),
            @Parameter(name = "deptId", description = "部门ID（部门空间自动获取用户所属部门）")
    })
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:query')")
    public CommonResult<CloudFolderContentRespVO> getFolderContent(
            @RequestParam(value = "folderId", required = false) Long folderId,
            @RequestParam("spaceType") Integer spaceType,
            @RequestParam(value = "deptId", required = false) Long deptId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long effectiveDeptId = getEffectiveDeptId(spaceType, deptId);
        
        // 根据空间类型决定查询参数
        // 个人空间：按 userId 过滤
        // 部门空间：按 deptId 过滤（不按 userId）
        // 企业空间：不过滤
        Long queryUserId = CloudSpaceTypeEnum.PERSONAL.getType().equals(spaceType) ? userId : null;
        Long queryDeptId = CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType) ? effectiveDeptId : null;
        
        // 获取子文件夹
        List<CloudFolderDO> folders = cloudFolderService.getChildFolders(folderId, spaceType, queryUserId, queryDeptId);
        
        // 部门空间：根据可见范围过滤文件夹
        if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType)) {
            folders = folders.stream()
                    .filter(folder -> cloudPermissionService.canAccessFolder(folder.getId(), userId, effectiveDeptId))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        // 获取文件（需要按空间类型过滤）
        List<CloudFileDO> files = cloudFileService.getFilesByFolderAndSpace(folderId, spaceType, queryUserId, queryDeptId);
        
        // 转换文件夹 VO 并填充额外信息
        List<CloudFolderRespVO> folderRespList = BeanUtils.toBean(folders, CloudFolderRespVO.class);
        
        // 收集所有用户ID（文件夹创建者 + 文件上传者）
        List<Long> allUserIds = new java.util.ArrayList<>();
        folders.stream()
                .map(CloudFolderDO::getUserId)
                .filter(id -> id != null)
                .forEach(allUserIds::add);
        files.stream()
                .map(CloudFileDO::getUserId)
                .filter(id -> id != null)
                .forEach(allUserIds::add);
        List<Long> distinctUserIds = allUserIds.stream().distinct().collect(java.util.stream.Collectors.toList());
        
        // 批量获取用户信息
        java.util.Map<Long, String> userNameMap = new java.util.HashMap<>();
        if (!distinctUserIds.isEmpty()) {
            List<AdminUserRespDTO> users = adminUserApi.getUserList(distinctUserIds).getCheckedData();
            if (users != null) {
                for (AdminUserRespDTO user : users) {
                    userNameMap.put(user.getId(), user.getNickname());
                }
            }
        }
        
        // 填充文件夹的创建者名称和大小
        for (int i = 0; i < folderRespList.size(); i++) {
            CloudFolderRespVO folderResp = folderRespList.get(i);
            CloudFolderDO folder = folders.get(i);
            
            // 设置创建者名称
            if (folder.getUserId() != null) {
                folderResp.setUserName(userNameMap.get(folder.getUserId()));
            }
            
            // 计算文件夹大小
            Long totalSize = cloudFolderService.calculateFolderSize(folder.getId());
            folderResp.setTotalSize(totalSize);
        }
        
        // 转换文件 VO 并填充创建者名称
        List<CloudFileRespVO> fileRespList = BeanUtils.toBean(files, CloudFileRespVO.class);
        for (int i = 0; i < fileRespList.size(); i++) {
            CloudFileRespVO fileResp = fileRespList.get(i);
            CloudFileDO file = files.get(i);
            
            // 设置创建者名称
            if (file.getUserId() != null) {
                fileResp.setUserName(userNameMap.get(file.getUserId()));
            }
        }
        
        // 组装响应
        CloudFolderContentRespVO respVO = new CloudFolderContentRespVO();
        respVO.setFolders(folderRespList);
        respVO.setFiles(fileRespList);
        respVO.setTotal(folders.size() + files.size());
        
        return success(respVO);
    }

    @GetMapping("/path")
    @Operation(summary = "获取文件夹路径（面包屑）")
    @Parameter(name = "folderId", description = "文件夹ID", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:query')")
    public CommonResult<List<CloudFolderRespVO>> getFolderPath(@RequestParam("folderId") Long folderId) {
        List<CloudFolderRespVO> path = new ArrayList<>();
        Long currentId = folderId;
        
        // 从当前文件夹向上遍历到根目录
        while (currentId != null) {
            CloudFolderDO folder = cloudFolderService.getFolder(currentId);
            if (folder == null) break;
            path.add(0, BeanUtils.toBean(folder, CloudFolderRespVO.class));
            currentId = folder.getParentId();
        }
        
        return success(path);
    }

    @PostMapping("/create")
    @Operation(summary = "创建文件夹")
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:create')")
    public CommonResult<Long> createFolder(@Valid @RequestBody CloudFolderSaveReqVO createReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        // 部门空间：如果前端没传 deptId，使用当前用户所属部门
        if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(createReqVO.getSpaceType())) {
            if (createReqVO.getDeptId() == null) {
                createReqVO.setDeptId(getCurrentUserDeptId());
            }
        }
        return success(cloudFolderService.createFolder(createReqVO, userId));
    }

    @PutMapping("/update")
    @Operation(summary = "更新文件夹")
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:update')")
    public CommonResult<Boolean> updateFolder(@Valid @RequestBody CloudFolderSaveReqVO updateReqVO) {
        cloudFolderService.updateFolder(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除文件夹（移入回收站）")
    @Parameter(name = "id", description = "文件夹编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:delete')")
    public CommonResult<Boolean> deleteFolder(@RequestParam("id") Long id) {
        cloudFolderService.deleteFolder(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除文件夹")
    @Parameter(name = "ids", description = "文件夹编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:delete')")
    public CommonResult<Boolean> deleteFolderList(@RequestParam("ids") List<Long> ids) {
        cloudFolderService.deleteFolderList(ids);
        return success(true);
    }

    @DeleteMapping("/delete-batch")
    @Operation(summary = "批量删除文件夹")
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:delete')")
    public CommonResult<Boolean> deleteFolderBatch(@RequestBody CloudFolderBatchDeleteReqVO reqVO) {
        cloudFolderService.deleteFolderList(reqVO.getIds());
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取文件夹信息")
    @Parameter(name = "id", description = "文件夹编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:query')")
    public CommonResult<CloudFolderRespVO> getFolder(@RequestParam("id") Long id) {
        CloudFolderDO folder = cloudFolderService.getFolder(id);
        return success(BeanUtils.toBean(folder, CloudFolderRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获取子文件夹列表")
    @Parameters({
            @Parameter(name = "parentId", description = "父文件夹ID"),
            @Parameter(name = "spaceType", description = "空间类型", required = true),
            @Parameter(name = "deptId", description = "部门ID（部门空间自动获取用户所属部门）")
    })
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:query')")
    public CommonResult<List<CloudFolderRespVO>> getFolderList(
            @RequestParam(value = "parentId", required = false) Long parentId,
            @RequestParam("spaceType") Integer spaceType,
            @RequestParam(value = "deptId", required = false) Long deptId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long effectiveDeptId = getEffectiveDeptId(spaceType, deptId);
        // 根据空间类型决定查询参数
        Long queryUserId = CloudSpaceTypeEnum.PERSONAL.getType().equals(spaceType) ? userId : null;
        Long queryDeptId = CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType) ? effectiveDeptId : null;
        List<CloudFolderDO> folders = cloudFolderService.getChildFolders(parentId, spaceType, queryUserId, queryDeptId);
        return success(BeanUtils.toBean(folders, CloudFolderRespVO.class));
    }

    @GetMapping("/tree")
    @Operation(summary = "获取文件夹树")
    @Parameters({
            @Parameter(name = "spaceType", description = "空间类型", required = true),
            @Parameter(name = "deptId", description = "部门ID（部门空间自动获取用户所属部门）")
    })
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:query')")
    public CommonResult<List<CloudFolderTreeRespVO>> getFolderTree(
            @RequestParam("spaceType") Integer spaceType,
            @RequestParam(value = "deptId", required = false) Long deptId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long effectiveDeptId = getEffectiveDeptId(spaceType, deptId);
        // 根据空间类型决定查询参数
        Long queryUserId = CloudSpaceTypeEnum.PERSONAL.getType().equals(spaceType) ? userId : null;
        Long queryDeptId = CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType) ? effectiveDeptId : null;
        return success(cloudFolderService.getFolderTree(spaceType, queryUserId, queryDeptId));
    }

    @PostMapping("/move")
    @Operation(summary = "移动文件夹")
    @Parameters({
            @Parameter(name = "id", description = "文件夹ID", required = true),
            @Parameter(name = "targetFolderId", description = "目标文件夹ID")
    })
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:update')")
    public CommonResult<Boolean> moveFolder(
            @RequestParam("id") Long id,
            @RequestParam(value = "targetFolderId", required = false) Long targetFolderId) {
        cloudFolderService.moveFolder(id, targetFolderId);
        return success(true);
    }

    @PostMapping("/copy")
    @Operation(summary = "复制文件夹")
    @Parameters({
            @Parameter(name = "id", description = "文件夹ID", required = true),
            @Parameter(name = "targetFolderId", description = "目标文件夹ID")
    })
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:create')")
    public CommonResult<Long> copyFolder(
            @RequestParam("id") Long id,
            @RequestParam(value = "targetFolderId", required = false) Long targetFolderId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(cloudFolderService.copyFolder(id, targetFolderId, userId));
    }

    @PutMapping("/update-permission")
    @Operation(summary = "更新文件夹权限")
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:update')")
    public CommonResult<Boolean> updateFolderPermission(@Valid @RequestBody CloudFolderPermissionUpdateReqVO updateReqVO) {
        cloudFolderService.updateFolderPermission(updateReqVO.getId(), updateReqVO.getVisibleScope(), updateReqVO.getVisibleUserIds());
        return success(true);
    }

    @GetMapping("/visible-users")
    @Operation(summary = "获取文件夹可见用户列表")
    @Parameter(name = "folderId", description = "文件夹ID", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:folder:query')")
    public CommonResult<List<Long>> getFolderVisibleUsers(@RequestParam("folderId") Long folderId) {
        return success(cloudPermissionService.getFolderVisibleUserIds(folderId));
    }

}
