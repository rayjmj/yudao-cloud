package cn.iocoder.yudao.module.infra.service.cloud;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder.CloudFolderSaveReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder.CloudFolderTreeRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFileDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderPermissionDO;
import cn.iocoder.yudao.module.infra.dal.mysql.cloud.CloudFileMapper;
import cn.iocoder.yudao.module.infra.dal.mysql.cloud.CloudFolderMapper;
import cn.iocoder.yudao.module.infra.enums.CloudSpaceTypeEnum;
import cn.iocoder.yudao.module.infra.enums.cloud.FolderVisibleScopeEnum;
import cn.iocoder.yudao.module.infra.enums.CloudPermissionTargetTypeEnum;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.*;

/**
 * 云盘文件夹 Service 实现类
 */
@Service
@Validated
@Slf4j
public class CloudFolderServiceImpl implements CloudFolderService {

    @Resource
    private CloudFolderMapper cloudFolderMapper;

    @Resource
    private CloudFileMapper cloudFileMapper;

    @Resource
    private CloudPermissionService cloudPermissionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFolder(CloudFolderSaveReqVO createReqVO, Long userId) {
        // 1. 校验父文件夹存在，并处理权限继承
        String parentPath = "";
        Integer visibleScope = createReqVO.getVisibleScope();
        List<Long> visibleUserIds = createReqVO.getVisibleUserIds();
        
        if (createReqVO.getParentId() != null) {
            CloudFolderDO parentFolder = validateFolderExists(createReqVO.getParentId());
            parentPath = parentFolder.getPath();
            // 子文件夹继承父文件夹的可见范围
            visibleScope = parentFolder.getPermission();
            if (FolderVisibleScopeEnum.SPECIFIC_USERS.getScope().equals(visibleScope)) {
                // 继承父文件夹的指定人员列表
                visibleUserIds = cloudPermissionService.getFolderVisibleUserIds(parentFolder.getId());
            }
        } else {
            // 根文件夹：部门空间需要设置可见范围
            if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(createReqVO.getSpaceType())) {
                if (visibleScope == null) {
                    visibleScope = FolderVisibleScopeEnum.DEPT_ALL.getScope(); // 默认全部门可见
                }
                // 校验：指定人员可见时必须选择人员
                if (FolderVisibleScopeEnum.SPECIFIC_USERS.getScope().equals(visibleScope)) {
                    if (CollUtil.isEmpty(visibleUserIds)) {
                        throw exception(CLOUD_FOLDER_VISIBLE_USERS_EMPTY);
                    }
                }
            } else {
                visibleScope = FolderVisibleScopeEnum.DEPT_ALL.getScope(); // 非部门空间默认全可见
            }
        }

        // 2. 构建文件夹信息
        CloudFolderDO folder = BeanUtils.toBean(createReqVO, CloudFolderDO.class);
        folder.setPath(parentPath + "/" + createReqVO.getName());
        folder.setUserId(userId);
        folder.setDeleted(false);
        folder.setPermission(visibleScope); // 使用 permission 字段存储可见范围
        if (folder.getSort() == null) {
            folder.setSort(0);
        }

        // 3. 插入数据库
        cloudFolderMapper.insert(folder);

        // 4. 处理指定人员权限
        if (FolderVisibleScopeEnum.SPECIFIC_USERS.getScope().equals(visibleScope) 
                && CollUtil.isNotEmpty(visibleUserIds)) {
            cloudPermissionService.setFolderVisibleUsers(folder.getId(), visibleUserIds);
        }

        return folder.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFolder(CloudFolderSaveReqVO updateReqVO) {
        // 1. 校验存在
        CloudFolderDO existFolder = validateFolderExists(updateReqVO.getId());

        // 2. 更新文件夹
        CloudFolderDO updateObj = BeanUtils.toBean(updateReqVO, CloudFolderDO.class);

        // 3. 如果名称变更，需要更新自身及所有子文件夹的路径
        if (!Objects.equals(existFolder.getName(), updateReqVO.getName())) {
            String oldPath = existFolder.getPath();
            String newPath = oldPath.substring(0, oldPath.lastIndexOf("/") + 1) + updateReqVO.getName();
            updateObj.setPath(newPath);
            // 递归更新所有子文件夹的路径
            updateChildFolderPaths(existFolder.getId(), oldPath, newPath);
        }

        cloudFolderMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFolder(Long id) {
        // 1. 校验存在
        validateFolderExists(id);

        // 2. 软删除（移入回收站）
        CloudFolderDO updateObj = new CloudFolderDO();
        updateObj.setId(id);
        updateObj.setDeleted(true);
        updateObj.setDeletedTime(LocalDateTime.now());
        cloudFolderMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFolderList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            deleteFolder(id);
        }
    }

    @Override
    public void restoreFolder(Long id) {
        // 1. 校验存在
        CloudFolderDO folder = validateFolderExists(id);
        if (!folder.getDeleted()) {
            return; // 不在回收站
        }

        // 2. 恢复
        CloudFolderDO updateObj = new CloudFolderDO();
        updateObj.setId(id);
        updateObj.setDeleted(false);
        updateObj.setDeletedTime(null);
        cloudFolderMapper.updateById(updateObj);
    }

    @Override
    public void restoreFolderList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            restoreFolder(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteFolder(Long id) {
        // 1. 校验存在
        validateFolderExists(id);

        // 2. 递归删除所有子文件夹和子文件
        recursiveDeleteFolderContent(id);

        // 3. 删除权限配置
        cloudPermissionService.deletePermissionsByFolder(id);

        // 4. 彻底删除当前文件夹
        cloudFolderMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteFolderList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            permanentDeleteFolder(id);
        }
    }

    @Override
    public CloudFolderDO getFolder(Long id) {
        return cloudFolderMapper.selectById(id);
    }

    @Override
    public List<CloudFolderDO> getChildFolders(Long parentId, Integer spaceType, Long userId, Long deptId) {
        return cloudFolderMapper.selectByParentId(parentId, spaceType, userId, deptId, false);
    }

    @Override
    public List<CloudFolderTreeRespVO> getFolderTree(Integer spaceType, Long userId, Long deptId) {
        // 1. 获取根文件夹
        List<CloudFolderDO> rootFolders;
        if (CloudSpaceTypeEnum.PERSONAL.getType().equals(spaceType)) {
            rootFolders = cloudFolderMapper.selectPersonalRootFolders(userId);
        } else if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType)) {
            rootFolders = cloudFolderMapper.selectDeptRootFolders(deptId);
        } else {
            rootFolders = cloudFolderMapper.selectEnterpriseRootFolders();
        }

        // 2. 构建树形结构
        List<CloudFolderTreeRespVO> result = new ArrayList<>();
        for (CloudFolderDO folder : rootFolders) {
            CloudFolderTreeRespVO treeNode = convertToTreeNode(folder);
            // 检查是否有子文件夹
            List<CloudFolderDO> children = cloudFolderMapper.selectByParentId(folder.getId(), spaceType, userId, deptId, false);
            treeNode.setHasChildren(CollUtil.isNotEmpty(children));
            result.add(treeNode);
        }
        return result;
    }

    @Override
    public List<CloudFolderDO> getRecycleFolders(Integer spaceType, Long userId, Long deptId) {
        return cloudFolderMapper.selectRecycleFolders(spaceType, userId, deptId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveFolder(Long id, Long targetFolderId) {
        // 1. 校验源文件夹存在
        CloudFolderDO folder = validateFolderExists(id);

        // 2. 校验不能移动到自身
        if (Objects.equals(id, targetFolderId)) {
            throw exception(CLOUD_FOLDER_MOVE_TO_SELF);
        }

        // 3. 校验目标文件夹存在（如果不是根目录），并检查不能移动到子文件夹
        String newPath;
        if (targetFolderId != null) {
            CloudFolderDO targetFolder = validateFolderExists(targetFolderId);
            // 检查目标文件夹是否是源文件夹的子文件夹
            if (isChildFolder(id, targetFolderId)) {
                throw exception(CLOUD_FOLDER_MOVE_TO_CHILD);
            }
            newPath = targetFolder.getPath() + "/" + folder.getName();
        } else {
            newPath = "/" + folder.getName();
        }

        // 4. 更新文件夹（使用 LambdaUpdateWrapper 以支持更新 null 值）
        LambdaUpdateWrapper<CloudFolderDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(CloudFolderDO::getId, id)
                .set(CloudFolderDO::getParentId, targetFolderId)
                .set(CloudFolderDO::getPath, newPath);
        cloudFolderMapper.update(null, updateWrapper);

        // 5. 更新所有子文件夹的路径
        updateChildFolderPaths(id, folder.getPath(), newPath);
    }

    /**
     * 检查 targetFolderId 是否是 folderId 的子文件夹
     */
    private boolean isChildFolder(Long folderId, Long targetFolderId) {
        Long currentId = targetFolderId;
        while (currentId != null) {
            if (Objects.equals(currentId, folderId)) {
                return true;
            }
            CloudFolderDO folder = cloudFolderMapper.selectById(currentId);
            if (folder == null) {
                break;
            }
            currentId = folder.getParentId();
        }
        return false;
    }

    /**
     * 更新所有子文件夹的路径
     */
    private void updateChildFolderPaths(Long parentId, String oldPath, String newPath) {
        List<CloudFolderDO> children = cloudFolderMapper.selectByParentId(parentId, null, null, null, null);
        for (CloudFolderDO child : children) {
            String childNewPath = child.getPath().replace(oldPath, newPath);
            CloudFolderDO updateObj = new CloudFolderDO();
            updateObj.setId(child.getId());
            updateObj.setPath(childNewPath);
            cloudFolderMapper.updateById(updateObj);
            // 递归更新
            updateChildFolderPaths(child.getId(), child.getPath(), childNewPath);
        }
    }

    /**
     * 递归删除文件夹下的所有子文件夹和文件
     */
    private void recursiveDeleteFolderContent(Long folderId) {
        // 1. 递归删除子文件夹
        List<CloudFolderDO> childFolders = cloudFolderMapper.selectByParentId(folderId, null, null, null, null);
        for (CloudFolderDO child : childFolders) {
            recursiveDeleteFolderContent(child.getId());
            cloudPermissionService.deletePermissionsByFolder(child.getId());
            cloudFolderMapper.deleteById(child.getId());
        }
        // 2. 删除当前文件夹下的文件
        List<CloudFileDO> files = cloudFileMapper.selectByFolderId(folderId, null);
        for (CloudFileDO file : files) {
            cloudFileMapper.deleteById(file.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long copyFolder(Long id, Long targetFolderId, Long userId) {
        // 1. 校验源文件夹存在
        CloudFolderDO folder = validateFolderExists(id);

        // 2. 复制文件夹
        CloudFolderSaveReqVO createReqVO = new CloudFolderSaveReqVO();
        createReqVO.setName(folder.getName() + " - 副本");
        createReqVO.setParentId(targetFolderId);
        createReqVO.setSpaceType(folder.getSpaceType());
        createReqVO.setDeptId(folder.getDeptId());
        createReqVO.setPermission(folder.getPermission());
        createReqVO.setSort(folder.getSort());

        Long newFolderId = createFolder(createReqVO, userId);

        // 3. 递归复制子文件夹
        List<CloudFolderDO> childFolders = cloudFolderMapper.selectByParentId(id, null, null, null, false);
        for (CloudFolderDO child : childFolders) {
            copyFolder(child.getId(), newFolderId, userId);
        }

        // 4. 复制当前文件夹下的文件
        List<CloudFileDO> childFiles = cloudFileMapper.selectByFolderId(id, false);
        for (CloudFileDO file : childFiles) {
            CloudFileDO newFile = BeanUtils.toBean(file, CloudFileDO.class);
            newFile.setId(null);
            newFile.setFolderId(newFolderId);
            newFile.setUserId(userId);
            newFile.setCreateTime(null);
            newFile.setUpdateTime(null);
            cloudFileMapper.insert(newFile);
        }

        return newFolderId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearRecycleBin(Integer spaceType, Long userId, Long deptId) {
        // 1. 获取回收站中的文件夹
        List<CloudFolderDO> folders = getRecycleFolders(spaceType, userId, deptId);

        // 2. 彻底删除
        for (CloudFolderDO folder : folders) {
            permanentDeleteFolder(folder.getId());
        }
    }

    private CloudFolderDO validateFolderExists(Long id) {
        CloudFolderDO folder = cloudFolderMapper.selectById(id);
        if (folder == null) {
            throw exception(CLOUD_FOLDER_NOT_EXISTS);
        }
        return folder;
    }

    private CloudFolderTreeRespVO convertToTreeNode(CloudFolderDO folder) {
        CloudFolderTreeRespVO treeNode = new CloudFolderTreeRespVO();
        treeNode.setId(folder.getId());
        treeNode.setName(folder.getName());
        treeNode.setParentId(folder.getParentId());
        treeNode.setPath(folder.getPath());
        treeNode.setSpaceType(folder.getSpaceType());
        return treeNode;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFolderPermission(Long folderId, Integer visibleScope, List<Long> visibleUserIds) {
        // 1. 校验文件夹存在
        CloudFolderDO folder = validateFolderExists(folderId);
        
        // 2. 更新文件夹的 permission 字段
        CloudFolderDO updateObj = new CloudFolderDO();
        updateObj.setId(folderId);
        updateObj.setPermission(visibleScope);
        cloudFolderMapper.updateById(updateObj);
        
        // 3. 更新可见用户列表
        if (visibleScope != null && visibleScope == 2) {
            // 指定人员可见
            cloudPermissionService.setFolderVisibleUsers(folderId, visibleUserIds);
        } else {
            // 非指定人员可见，清空权限记录
            cloudPermissionService.setFolderVisibleUsers(folderId, null);
        }
    }

    @Override
    public Long calculateFolderSize(Long folderId) {
        if (folderId == null) {
            return 0L;
        }
        
        long totalSize = 0L;
        
        // 1. 获取当前文件夹下的所有文件大小
        List<CloudFileDO> files = cloudFileMapper.selectByFolderId(folderId, false);
        for (CloudFileDO file : files) {
            if (file.getSize() != null) {
                totalSize += file.getSize();
            }
        }
        
        // 2. 递归计算所有子文件夹的大小
        List<CloudFolderDO> subFolders = cloudFolderMapper.selectByParentId(folderId, null, null, null, false);
        for (CloudFolderDO subFolder : subFolders) {
            totalSize += calculateFolderSize(subFolder.getId());
        }
        
        return totalSize;
    }

}
