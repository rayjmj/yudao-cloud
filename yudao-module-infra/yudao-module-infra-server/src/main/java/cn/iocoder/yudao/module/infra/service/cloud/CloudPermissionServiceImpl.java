package cn.iocoder.yudao.module.infra.service.cloud;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.permission.CloudFolderPermissionSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderPermissionDO;
import cn.iocoder.yudao.module.infra.dal.mysql.cloud.CloudFolderMapper;
import cn.iocoder.yudao.module.infra.dal.mysql.cloud.CloudFolderPermissionMapper;
import cn.iocoder.yudao.module.infra.enums.CloudPermissionLevelEnum;
import cn.iocoder.yudao.module.infra.enums.CloudPermissionTargetTypeEnum;
import cn.iocoder.yudao.module.infra.enums.cloud.FolderVisibleScopeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.*;

/**
 * 云盘文件夹权限 Service 实现类
 */
@Service
@Validated
@Slf4j
public class CloudPermissionServiceImpl implements CloudPermissionService {

    @Resource
    private CloudFolderPermissionMapper cloudFolderPermissionMapper;

    @Resource
    private CloudFolderMapper cloudFolderMapper;

    @Override
    public Long createPermission(CloudFolderPermissionSaveReqVO createReqVO) {
        // 1. 检查是否已存在相同的权限配置
        CloudFolderPermissionDO existPermission = getExistingPermission(
                createReqVO.getFolderId(),
                createReqVO.getTargetType(),
                createReqVO.getTargetId()
        );
        if (existPermission != null) {
            throw exception(CLOUD_PERMISSION_EXISTS);
        }

        // 2. 创建权限
        CloudFolderPermissionDO permission = BeanUtils.toBean(createReqVO, CloudFolderPermissionDO.class);
        cloudFolderPermissionMapper.insert(permission);
        return permission.getId();
    }

    @Override
    public List<Long> createPermissionList(List<CloudFolderPermissionSaveReqVO> createReqVOs) {
        List<Long> ids = new ArrayList<>();
        for (CloudFolderPermissionSaveReqVO createReqVO : createReqVOs) {
            try {
                ids.add(createPermission(createReqVO));
            } catch (Exception e) {
                log.warn("创建权限失败: {}", e.getMessage());
            }
        }
        return ids;
    }

    @Override
    public void updatePermission(CloudFolderPermissionSaveReqVO updateReqVO) {
        // 1. 校验存在
        validatePermissionExists(updateReqVO.getId());

        // 2. 更新权限
        CloudFolderPermissionDO updateObj = BeanUtils.toBean(updateReqVO, CloudFolderPermissionDO.class);
        cloudFolderPermissionMapper.updateById(updateObj);
    }

    @Override
    public void deletePermission(Long id) {
        // 1. 校验存在
        validatePermissionExists(id);

        // 2. 删除权限
        cloudFolderPermissionMapper.deleteById(id);
    }

    @Override
    public void deletePermissionList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            deletePermission(id);
        }
    }

    @Override
    public void deletePermissionsByFolder(Long folderId) {
        cloudFolderPermissionMapper.deleteByFolderId(folderId);
    }

    @Override
    public CloudFolderPermissionDO getPermission(Long id) {
        return cloudFolderPermissionMapper.selectById(id);
    }

    @Override
    public List<CloudFolderPermissionDO> getPermissionsByFolder(Long folderId) {
        return cloudFolderPermissionMapper.selectByFolderId(folderId);
    }

    @Override
    public Integer getUserPermissionLevel(Long folderId, Long userId, Set<Long> roleIds, Long deptId) {
        Integer maxLevel = null;

        // 1. 检查用户直接权限
        CloudFolderPermissionDO userPermission = cloudFolderPermissionMapper.selectByFolderAndUser(folderId, userId);
        if (userPermission != null) {
            maxLevel = userPermission.getPermission();
        }

        // 2. 检查角色权限
        if (CollUtil.isNotEmpty(roleIds)) {
            List<CloudFolderPermissionDO> rolePermissions = cloudFolderPermissionMapper.selectByFolderAndRoles(folderId, roleIds);
            for (CloudFolderPermissionDO permission : rolePermissions) {
                if (maxLevel == null || permission.getPermission() > maxLevel) {
                    maxLevel = permission.getPermission();
                }
            }
        }

        // 3. 检查部门权限
        if (deptId != null) {
            CloudFolderPermissionDO deptPermission = cloudFolderPermissionMapper.selectByFolderAndDept(folderId, deptId);
            if (deptPermission != null) {
                if (maxLevel == null || deptPermission.getPermission() > maxLevel) {
                    maxLevel = deptPermission.getPermission();
                }
            }
        }

        return maxLevel;
    }

    @Override
    public boolean hasPermission(Long folderId, Long userId, Set<Long> roleIds, Long deptId, Integer requiredLevel) {
        Integer userLevel = getUserPermissionLevel(folderId, userId, roleIds, deptId);
        return userLevel != null && userLevel >= requiredLevel;
    }

    @Override
    public List<Long> getUserAccessibleFolderIds(Long userId, Set<Long> roleIds, Long deptId) {
        Set<Long> folderIds = new HashSet<>();

        // 1. 获取用户直接权限的文件夹
        List<CloudFolderPermissionDO> userPermissions = cloudFolderPermissionMapper.selectByTargetUser(userId);
        for (CloudFolderPermissionDO permission : userPermissions) {
            folderIds.add(permission.getFolderId());
        }

        // 2. 获取角色权限的文件夹
        if (CollUtil.isNotEmpty(roleIds)) {
            List<CloudFolderPermissionDO> rolePermissions = cloudFolderPermissionMapper.selectByTargetRoles(roleIds);
            for (CloudFolderPermissionDO permission : rolePermissions) {
                folderIds.add(permission.getFolderId());
            }
        }

        // 3. 获取部门权限的文件夹
        if (deptId != null) {
            List<CloudFolderPermissionDO> deptPermissions = cloudFolderPermissionMapper.selectByTargetDept(deptId);
            for (CloudFolderPermissionDO permission : deptPermissions) {
                folderIds.add(permission.getFolderId());
            }
        }

        return new ArrayList<>(folderIds);
    }

    @Override
    public boolean canView(Long folderId, Long userId, Set<Long> roleIds, Long deptId) {
        return hasPermission(folderId, userId, roleIds, deptId, CloudPermissionLevelEnum.VIEW.getLevel());
    }

    @Override
    public boolean canUpload(Long folderId, Long userId, Set<Long> roleIds, Long deptId) {
        return hasPermission(folderId, userId, roleIds, deptId, CloudPermissionLevelEnum.UPLOAD.getLevel());
    }

    @Override
    public boolean canEdit(Long folderId, Long userId, Set<Long> roleIds, Long deptId) {
        return hasPermission(folderId, userId, roleIds, deptId, CloudPermissionLevelEnum.EDIT.getLevel());
    }

    @Override
    public boolean canManage(Long folderId, Long userId, Set<Long> roleIds, Long deptId) {
        return hasPermission(folderId, userId, roleIds, deptId, CloudPermissionLevelEnum.MANAGE.getLevel());
    }

    private CloudFolderPermissionDO validatePermissionExists(Long id) {
        CloudFolderPermissionDO permission = cloudFolderPermissionMapper.selectById(id);
        if (permission == null) {
            throw exception(CLOUD_PERMISSION_NOT_EXISTS);
        }
        return permission;
    }

    private CloudFolderPermissionDO getExistingPermission(Long folderId, Integer targetType, Long targetId) {
        if (CloudPermissionTargetTypeEnum.USER.getType().equals(targetType)) {
            return cloudFolderPermissionMapper.selectByFolderAndUser(folderId, targetId);
        } else if (CloudPermissionTargetTypeEnum.ROLE.getType().equals(targetType)) {
            return cloudFolderPermissionMapper.selectByFolderAndRole(folderId, targetId);
        } else if (CloudPermissionTargetTypeEnum.DEPARTMENT.getType().equals(targetType)) {
            return cloudFolderPermissionMapper.selectByFolderAndDept(folderId, targetId);
        }
        return null;
    }

    @Override
    public List<Long> getFolderVisibleUserIds(Long folderId) {
        List<CloudFolderPermissionDO> permissions = cloudFolderPermissionMapper.selectByFolderId(folderId);
        return permissions.stream()
                .filter(p -> CloudPermissionTargetTypeEnum.USER.getType().equals(p.getTargetType()))
                .map(CloudFolderPermissionDO::getTargetId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setFolderVisibleUsers(Long folderId, List<Long> userIds) {
        // 1. 删除原有的用户权限
        cloudFolderPermissionMapper.deleteByFolderAndTargetType(folderId, CloudPermissionTargetTypeEnum.USER.getType());
        
        // 2. 添加新的用户权限（去重处理）
        if (CollUtil.isNotEmpty(userIds)) {
            // 去重
            List<Long> distinctUserIds = userIds.stream().distinct().collect(Collectors.toList());
            for (Long userId : distinctUserIds) {
                CloudFolderPermissionDO permission = new CloudFolderPermissionDO();
                permission.setFolderId(folderId);
                permission.setTargetType(CloudPermissionTargetTypeEnum.USER.getType());
                permission.setTargetId(userId);
                permission.setPermission(CloudPermissionLevelEnum.VIEW.getLevel()); // 默认查看权限
                cloudFolderPermissionMapper.insert(permission);
            }
        }
    }

    @Override
    public boolean canAccessFolder(Long folderId, Long userId, Long deptId) {
        CloudFolderDO folder = cloudFolderMapper.selectById(folderId);
        if (folder == null) {
            return false;
        }
        
        // 创建者始终有权限
        if (userId != null && userId.equals(folder.getUserId())) {
            return true;
        }
        
        Integer visibleScope = folder.getPermission();
        
        // 全部门可见
        if (FolderVisibleScopeEnum.DEPT_ALL.getScope().equals(visibleScope)) {
            return deptId != null && deptId.equals(folder.getDeptId());
        }
        
        // 仅创建者可见
        if (FolderVisibleScopeEnum.CREATOR_ONLY.getScope().equals(visibleScope)) {
            return false;
        }
        
        // 指定人员可见
        if (FolderVisibleScopeEnum.SPECIFIC_USERS.getScope().equals(visibleScope)) {
            CloudFolderPermissionDO permission = cloudFolderPermissionMapper.selectByFolderAndUser(folderId, userId);
            return permission != null;
        }
        
        return false;
    }

}
