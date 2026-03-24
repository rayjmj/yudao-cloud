package cn.iocoder.yudao.module.infra.service.cloud;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share.CloudSharePageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share.CloudShareSaveReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share.CloudShareUpdateReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFileDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudShareDO;
import cn.iocoder.yudao.module.infra.dal.mysql.cloud.CloudFileMapper;
import cn.iocoder.yudao.module.infra.dal.mysql.cloud.CloudFolderMapper;
import cn.iocoder.yudao.module.infra.dal.mysql.cloud.CloudShareMapper;
import cn.iocoder.yudao.module.infra.enums.CloudResourceTypeEnum;
import cn.iocoder.yudao.module.infra.enums.CloudShareStatusEnum;
import cn.iocoder.yudao.module.infra.enums.CloudSpaceTypeEnum;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.*;

/**
 * 云盘分享 Service 实现类
 */
@Service
@Validated
@Slf4j
public class CloudShareServiceImpl implements CloudShareService {

    @Resource
    private CloudShareMapper cloudShareMapper;

    @Resource
    private CloudFileMapper cloudFileMapper;

    @Resource
    private CloudFolderMapper cloudFolderMapper;

    @Resource
    private CloudPermissionService cloudPermissionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createShare(CloudShareSaveReqVO createReqVO, Long userId) {
        // 1. 获取资源名称和空间类型
        String resourceName = getResourceName(createReqVO.getResourceType(), createReqVO.getResourceId());
        Integer spaceType = getResourceSpaceType(createReqVO.getResourceType(), createReqVO.getResourceId());

        // 2. 创建分享
        CloudShareDO share = BeanUtils.toBean(createReqVO, CloudShareDO.class);
        share.setResourceName(resourceName);
        share.setSpaceType(spaceType);
        share.setShareCode(generateShareCode());
        share.setViewCount(0);
        share.setDownloadCount(0);
        share.setStatus(CloudShareStatusEnum.ACTIVE.getStatus());
        share.setCreatorUserId(userId);

        cloudShareMapper.insert(share);
        return share.getId();
    }

    @Override
    public void updateShare(CloudShareSaveReqVO updateReqVO) {
        // 1. 校验存在
        validateShareExists(updateReqVO.getId());

        // 2. 更新分享
        CloudShareDO updateObj = BeanUtils.toBean(updateReqVO, CloudShareDO.class);
        cloudShareMapper.updateById(updateObj);
    }

    @Override
    public void updateShareSettings(CloudShareUpdateReqVO updateReqVO) {
        // 1. 校验存在
        validateShareExists(updateReqVO.getId());

        // 2. 更新分享设置
        CloudShareDO updateObj = new CloudShareDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setPassword(updateReqVO.getPassword());
        updateObj.setExpireTime(updateReqVO.getExpireTime());
        updateObj.setMaxDownloadCount(updateReqVO.getMaxDownloadCount());
        cloudShareMapper.updateById(updateObj);
    }

    @Override
    public void cancelShare(Long id) {
        // 1. 校验存在
        validateShareExists(id);

        // 2. 取消分享
        CloudShareDO updateObj = new CloudShareDO();
        updateObj.setId(id);
        updateObj.setStatus(CloudShareStatusEnum.CANCELLED.getStatus());
        cloudShareMapper.updateById(updateObj);
    }

    @Override
    public void cancelShareList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            cancelShare(id);
        }
    }

    @Override
    public void deleteShare(Long id) {
        // 1. 校验存在
        validateShareExists(id);

        // 2. 删除分享
        cloudShareMapper.deleteById(id);
    }

    @Override
    public CloudShareDO getShare(Long id) {
        return cloudShareMapper.selectById(id);
    }

    @Override
    public CloudShareDO getShareByCode(String shareCode) {
        return cloudShareMapper.selectByShareCode(shareCode);
    }

    @Override
    public List<CloudShareDO> getSharesByUser(Long userId) {
        return cloudShareMapper.selectByCreatorUserId(userId);
    }

    @Override
    public PageResult<CloudShareDO> getSharePage(CloudSharePageReqVO pageReqVO, Long userId) {
        return cloudShareMapper.selectPageByCreator(userId, pageReqVO.getStatus(),
                pageReqVO.getSpaceType(),
                pageReqVO.getPageNo(), pageReqVO.getPageSize());
    }

    @Override
    public CloudShareDO validateShareAccess(String shareCode, String password) {
        // 1. 获取分享
        CloudShareDO share = cloudShareMapper.selectActiveByShareCode(shareCode);
        if (share == null) {
            throw exception(CLOUD_SHARE_NOT_EXISTS);
        }

        // 2. 检查分享是否有效
        if (!isShareValid(share)) {
            throw exception(CLOUD_SHARE_EXPIRED);
        }

        // 3. 验证提取码
        if (share.getPassword() != null && !share.getPassword().isEmpty()) {
            if (password == null || !Objects.equals(share.getPassword(), password)) {
                throw exception(CLOUD_SHARE_PASSWORD_ERROR);
            }
        }

        return share;
    }

    @Override
    public void incrementViewCount(Long id) {
        CloudShareDO share = cloudShareMapper.selectById(id);
        if (share != null) {
            CloudShareDO updateObj = new CloudShareDO();
            updateObj.setId(id);
            updateObj.setViewCount(share.getViewCount() + 1);
            cloudShareMapper.updateById(updateObj);
        }
    }

    @Override
    public void incrementDownloadCount(Long id) {
        CloudShareDO share = cloudShareMapper.selectById(id);
        if (share != null) {
            CloudShareDO updateObj = new CloudShareDO();
            updateObj.setId(id);
            updateObj.setDownloadCount(share.getDownloadCount() + 1);
            cloudShareMapper.updateById(updateObj);
        }
    }

    @Override
    public boolean isShareValid(CloudShareDO share) {
        // 1. 检查状态
        if (!CloudShareStatusEnum.ACTIVE.getStatus().equals(share.getStatus())) {
            return false;
        }

        // 2. 检查过期时间
        if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
            return false;
        }

        // 3. 检查下载次数
        if (share.getMaxDownloadCount() != null && share.getDownloadCount() >= share.getMaxDownloadCount()) {
            return false;
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpiredShares() {
        // 查询所有活跃的分享，检查是否过期
        List<CloudShareDO> activeShares = cloudShareMapper.selectByCreatorAndStatus(null, CloudShareStatusEnum.ACTIVE.getStatus());
        LocalDateTime now = LocalDateTime.now();

        for (CloudShareDO share : activeShares) {
            boolean expired = false;
            
            // 检查过期时间
            if (share.getExpireTime() != null && share.getExpireTime().isBefore(now)) {
                expired = true;
            }
            
            // 检查下载次数
            if (share.getMaxDownloadCount() != null && share.getDownloadCount() >= share.getMaxDownloadCount()) {
                expired = true;
            }

            if (expired) {
                CloudShareDO updateObj = new CloudShareDO();
                updateObj.setId(share.getId());
                updateObj.setStatus(CloudShareStatusEnum.EXPIRED.getStatus());
                cloudShareMapper.updateById(updateObj);
            }
        }
    }

    @Override
    public String generateShareCode() {
        // 生成8位随机分享码
        return RandomUtil.randomString(8);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CloudShareDO refreshShareCode(Long id) {
        // 1. 校验存在
        CloudShareDO share = validateShareExists(id);

        // 2. 生成新的分享码
        CloudShareDO updateObj = new CloudShareDO();
        updateObj.setId(id);
        updateObj.setShareCode(generateShareCode());
        cloudShareMapper.updateById(updateObj);

        // 3. 返回更新后的分享信息
        return cloudShareMapper.selectById(id);
    }

    @Override
    public String getShareDownloadUrl(String shareCode, Long fileId) {
        // 1. 获取分享信息
        CloudShareDO share = cloudShareMapper.selectActiveByShareCode(shareCode);
        if (share == null) {
            throw exception(CLOUD_SHARE_NOT_EXISTS);
        }

        // 2. 检查分享是否有效
        if (!isShareValid(share)) {
            throw exception(CLOUD_SHARE_EXPIRED);
        }

        // 3. 获取文件ID
        Long targetFileId = fileId;
        if (targetFileId == null) {
            // 如果分享的是文件，直接使用资源ID
            if (CloudResourceTypeEnum.FILE.getType().equals(share.getResourceType())) {
                targetFileId = share.getResourceId();
            } else {
                throw exception(CLOUD_FILE_NOT_EXISTS);
            }
        }

        // 4. 获取文件下载URL
        CloudFileDO file = cloudFileMapper.selectById(targetFileId);
        if (file == null) {
            throw exception(CLOUD_FILE_NOT_EXISTS);
        }

        return file.getUrl();
    }

    private CloudShareDO validateShareExists(Long id) {
        CloudShareDO share = cloudShareMapper.selectById(id);
        if (share == null) {
            throw exception(CLOUD_SHARE_NOT_EXISTS);
        }
        return share;
    }

    private String getResourceName(Integer resourceType, Long resourceId) {
        if (CloudResourceTypeEnum.FILE.getType().equals(resourceType)) {
            CloudFileDO file = cloudFileMapper.selectById(resourceId);
            return file != null ? file.getName() : "";
        } else {
            CloudFolderDO folder = cloudFolderMapper.selectById(resourceId);
            return folder != null ? folder.getName() : "";
        }
    }

    private Integer getResourceSpaceType(Integer resourceType, Long resourceId) {
        if (CloudResourceTypeEnum.FILE.getType().equals(resourceType)) {
            CloudFileDO file = cloudFileMapper.selectById(resourceId);
            return file != null ? file.getSpaceType() : null;
        } else {
            CloudFolderDO folder = cloudFolderMapper.selectById(resourceId);
            return folder != null ? folder.getSpaceType() : null;
        }
    }

    @Override
    public CloudShareDO validateShareAccessWithPermission(String shareCode, Long userId) {
        // 1. 获取分享信息
        CloudShareDO share = cloudShareMapper.selectActiveByShareCode(shareCode);
        if (share == null) {
            throw exception(CLOUD_SHARE_NOT_EXISTS);
        }

        // 2. 检查分享是否有效
        if (!isShareValid(share)) {
            throw exception(CLOUD_SHARE_EXPIRED);
        }

        // 3. 如果是分享创建者，直接允许访问
        if (Objects.equals(share.getCreatorUserId(), userId)) {
            return share;
        }

        // 4. 检查用户对原资源的访问权限
        boolean hasPermission = checkResourcePermission(share.getResourceType(), share.getResourceId(), userId);
        if (!hasPermission) {
            throw exception(CLOUD_SHARE_ACCESS_DENIED);
        }

        return share;
    }

    @Override
    public String getShareDownloadUrlWithPermission(String shareCode, Long fileId, Long userId) {
        // 1. 验证分享访问权限
        CloudShareDO share = validateShareAccessWithPermission(shareCode, userId);

        // 2. 获取文件ID
        Long targetFileId = fileId;
        if (targetFileId == null) {
            // 如果分享的是文件，直接使用资源ID
            if (CloudResourceTypeEnum.FILE.getType().equals(share.getResourceType())) {
                targetFileId = share.getResourceId();
            } else {
                throw exception(CLOUD_FILE_NOT_EXISTS);
            }
        }

        // 3. 获取文件信息
        CloudFileDO file = cloudFileMapper.selectById(targetFileId);
        if (file == null) {
            throw exception(CLOUD_FILE_NOT_EXISTS);
        }

        // 4. 如果下载的是文件夹内的文件，需要验证文件是否属于分享的文件夹
        if (fileId != null && CloudResourceTypeEnum.FOLDER.getType().equals(share.getResourceType())) {
            if (!isFileInFolder(file, share.getResourceId())) {
                throw exception(CLOUD_SHARE_ACCESS_DENIED);
            }
        }

        return file.getUrl();
    }

    /**
     * 检查用户对资源的访问权限
     */
    private boolean checkResourcePermission(Integer resourceType, Long resourceId, Long userId) {
        // 获取用户的部门ID
        Long userDeptId = SecurityFrameworkUtils.getLoginUserDeptId();

        if (CloudResourceTypeEnum.FILE.getType().equals(resourceType)) {
            // 文件权限检查
            CloudFileDO file = cloudFileMapper.selectById(resourceId);
            if (file == null) {
                return false;
            }
            return checkFilePermission(file, userId, userDeptId);
        } else {
            // 文件夹权限检查
            CloudFolderDO folder = cloudFolderMapper.selectById(resourceId);
            if (folder == null) {
                return false;
            }
            return checkFolderPermission(folder, userId, userDeptId);
        }
    }

    /**
     * 检查文件访问权限
     */
    private boolean checkFilePermission(CloudFileDO file, Long userId, Long userDeptId) {
        // 1. 文件上传者可以访问
        if (Objects.equals(file.getUserId(), userId)) {
            return true;
        }

        // 2. 根据空间类型检查权限
        Integer spaceType = file.getSpaceType();
        if (CloudSpaceTypeEnum.PERSONAL.getType().equals(spaceType)) {
            // 个人空间：只有文件所有者可访问
            return Objects.equals(file.getUserId(), userId);
        } else if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType)) {
            // 部门空间：同一部门的用户可访问
            return userDeptId != null && Objects.equals(file.getDeptId(), userDeptId);
        } else if (CloudSpaceTypeEnum.ENTERPRISE.getType().equals(spaceType)) {
            // 企业空间：所有登录用户可访问
            return true;
        }

        // 3. 检查文件夹权限
        if (file.getFolderId() != null) {
            return cloudPermissionService.canView(file.getFolderId(), userId, Collections.emptySet(), userDeptId);
        }

        return false;
    }

    /**
     * 检查文件夹访问权限
     */
    private boolean checkFolderPermission(CloudFolderDO folder, Long userId, Long userDeptId) {
        // 1. 文件夹创建者可以访问
        if (Objects.equals(folder.getCreator(), String.valueOf(userId))) {
            return true;
        }

        // 2. 根据空间类型检查权限
        Integer spaceType = folder.getSpaceType();
        if (CloudSpaceTypeEnum.PERSONAL.getType().equals(spaceType)) {
            // 个人空间：只有创建者可访问
            return Objects.equals(folder.getCreator(), String.valueOf(userId));
        } else if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType)) {
            // 部门空间：同一部门的用户可访问
            return userDeptId != null && Objects.equals(folder.getDeptId(), userDeptId);
        } else if (CloudSpaceTypeEnum.ENTERPRISE.getType().equals(spaceType)) {
            // 企业空间：所有登录用户可访问
            return true;
        }

        // 3. 检查文件夹权限配置
        return cloudPermissionService.canView(folder.getId(), userId, Collections.emptySet(), userDeptId);
    }

    /**
     * 检查文件是否在指定文件夹内（包括子文件夹）
     */
    private boolean isFileInFolder(CloudFileDO file, Long folderId) {
        Long currentFolderId = file.getFolderId();
        while (currentFolderId != null) {
            if (Objects.equals(currentFolderId, folderId)) {
                return true;
            }
            // 获取父文件夹
            CloudFolderDO folder = cloudFolderMapper.selectById(currentFolderId);
            if (folder == null) {
                break;
            }
            currentFolderId = folder.getParentId();
        }
        return false;
    }

}
