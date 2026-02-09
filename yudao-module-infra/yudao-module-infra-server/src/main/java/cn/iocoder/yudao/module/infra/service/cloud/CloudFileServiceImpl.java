package cn.iocoder.yudao.module.infra.service.cloud;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudFileUploadReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudListItemRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudListReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFileDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderDO;
import cn.iocoder.yudao.module.infra.dal.mysql.cloud.CloudFileMapper;
import cn.iocoder.yudao.module.infra.dal.mysql.cloud.CloudFolderMapper;
import cn.iocoder.yudao.module.infra.enums.CloudSpaceTypeEnum;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.*;

/**
 * 云盘文件 Service 实现类
 */
@Service
@Validated
@Slf4j
public class CloudFileServiceImpl implements CloudFileService {

    @Resource
    private CloudFileMapper cloudFileMapper;

    @Resource
    private CloudFolderMapper cloudFolderMapper;

    @Resource
    private FileService fileService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CloudFileDO uploadFile(CloudFileUploadReqVO uploadReqVO, Long userId) throws Exception {
        MultipartFile file = uploadReqVO.getFile();
        
        // 1. 上传文件到文件存储
        String url = fileService.createFile(file.getBytes(), file.getOriginalFilename(), null, file.getContentType());

        // 2. 获取文件夹路径
        String folderPath = "";
        if (uploadReqVO.getFolderId() != null) {
            CloudFolderDO folder = cloudFolderMapper.selectById(uploadReqVO.getFolderId());
            if (folder != null) {
                folderPath = folder.getPath();
            }
        }

        // 3. 创建云盘文件记录
        CloudFileDO cloudFile = new CloudFileDO();
        cloudFile.setName(file.getOriginalFilename());
        cloudFile.setOriginalName(file.getOriginalFilename());
        cloudFile.setFolderId(uploadReqVO.getFolderId());
        cloudFile.setPath(folderPath + "/" + file.getOriginalFilename());
        cloudFile.setUrl(url);
        cloudFile.setSize(file.getSize());
        cloudFile.setType(file.getContentType());
        cloudFile.setExtension(FileUtil.extName(file.getOriginalFilename()));
        cloudFile.setSpaceType(uploadReqVO.getSpaceType());
        cloudFile.setDeptId(uploadReqVO.getDeptId());
        cloudFile.setUserId(userId);
        cloudFile.setDeleted(false);

        cloudFileMapper.insert(cloudFile);
        return cloudFile;
    }

    @Override
    public void renameFile(Long id, String newName) {
        // 1. 校验存在
        CloudFileDO file = validateFileExists(id);

        // 2. 更新文件名
        CloudFileDO updateObj = new CloudFileDO();
        updateObj.setId(id);
        updateObj.setName(newName);
        
        // 更新路径中的文件名
        String newPath = file.getPath().substring(0, file.getPath().lastIndexOf("/") + 1) + newName;
        updateObj.setPath(newPath);
        
        // 更新扩展名
        updateObj.setExtension(FileUtil.extName(newName));
        
        cloudFileMapper.updateById(updateObj);
    }

    @Override
    public void deleteFile(Long id) {
        // 1. 校验存在
        validateFileExists(id);

        // 2. 软删除（移入回收站）
        CloudFileDO updateObj = new CloudFileDO();
        updateObj.setId(id);
        updateObj.setDeleted(true);
        updateObj.setDeletedTime(LocalDateTime.now());
        cloudFileMapper.updateById(updateObj);
    }

    @Override
    public void deleteFileList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            deleteFile(id);
        }
    }

    @Override
    public void restoreFile(Long id) {
        // 1. 校验存在
        CloudFileDO file = validateFileExists(id);
        if (!file.getDeleted()) {
            return; // 不在回收站
        }

        // 2. 恢复
        CloudFileDO updateObj = new CloudFileDO();
        updateObj.setId(id);
        updateObj.setDeleted(false);
        updateObj.setDeletedTime(null);
        cloudFileMapper.updateById(updateObj);
    }

    @Override
    public void restoreFileList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            restoreFile(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteFile(Long id) {
        // 1. 校验存在
        CloudFileDO file = validateFileExists(id);

        // 2. 删除存储的文件
        if (file.getFileId() != null) {
            try {
                fileService.deleteFile(file.getFileId());
            } catch (Exception e) {
                log.error("删除存储文件失败: {}", e.getMessage());
            }
        }

        // 3. 删除数据库记录
        cloudFileMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteFileList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            permanentDeleteFile(id);
        }
    }

    @Override
    public CloudFileDO getFile(Long id) {
        return cloudFileMapper.selectById(id);
    }

    @Override
    public List<CloudFileDO> getFilesByFolder(Long folderId) {
        return cloudFileMapper.selectByFolderId(folderId, false);
    }

    @Override
    public List<CloudFileDO> getFilesByFolderAndSpace(Long folderId, Integer spaceType, Long userId, Long deptId) {
        return cloudFileMapper.selectByFolderAndSpace(folderId, spaceType, userId, deptId);
    }

    @Override
    public List<CloudListItemRespVO> getListItems(CloudListReqVO reqVO, Long userId) {
        List<CloudListItemRespVO> result = new ArrayList<>();
        Integer spaceType = reqVO.getSpaceType();
        Long folderId = reqVO.getFolderId();
        Long deptId = reqVO.getDeptId();

        // 1. 获取文件夹列表
        List<CloudFolderDO> folders;
        if (folderId == null) {
            // 根目录
            if (CloudSpaceTypeEnum.PERSONAL.getType().equals(spaceType)) {
                folders = cloudFolderMapper.selectPersonalRootFolders(userId);
            } else if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType)) {
                folders = cloudFolderMapper.selectDeptRootFolders(deptId);
            } else {
                folders = cloudFolderMapper.selectEnterpriseRootFolders();
            }
        } else {
            folders = cloudFolderMapper.selectByParentId(folderId, spaceType, 
                    CloudSpaceTypeEnum.PERSONAL.getType().equals(spaceType) ? userId : null, 
                    deptId, false);
        }

        // 2. 转换文件夹为列表项
        for (CloudFolderDO folder : folders) {
            CloudListItemRespVO item = convertFolderToListItem(folder);
            result.add(item);
        }

        // 3. 获取文件列表
        List<CloudFileDO> files;
        if (folderId == null) {
            // 根目录
            if (CloudSpaceTypeEnum.PERSONAL.getType().equals(spaceType)) {
                files = cloudFileMapper.selectPersonalRootFiles(userId);
            } else if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType)) {
                files = cloudFileMapper.selectDeptRootFiles(deptId);
            } else {
                files = cloudFileMapper.selectEnterpriseRootFiles();
            }
        } else {
            // 子文件夹：需要按空间类型和部门过滤
            files = cloudFileMapper.selectByFolderAndSpace(folderId, spaceType, 
                    CloudSpaceTypeEnum.PERSONAL.getType().equals(spaceType) ? userId : null, 
                    deptId);
        }

        // 4. 转换文件为列表项
        for (CloudFileDO file : files) {
            CloudListItemRespVO item = convertFileToListItem(file);
            result.add(item);
        }

        // 5. 搜索过滤
        if (reqVO.getKeyword() != null && !reqVO.getKeyword().isEmpty()) {
            String keyword = reqVO.getKeyword().toLowerCase();
            result = result.stream()
                    .filter(item -> item.getName().toLowerCase().contains(keyword))
                    .toList();
        }

        // 6. 排序
        String sortField = reqVO.getSortField();
        String sortOrder = reqVO.getSortOrder();
        if (sortField != null) {
            Comparator<CloudListItemRespVO> comparator = switch (sortField) {
                case "name" -> Comparator.comparing(CloudListItemRespVO::getName, String.CASE_INSENSITIVE_ORDER);
                case "size" -> Comparator.comparing(item -> item.getSize() != null ? item.getSize() : 0L);
                case "updateTime" -> Comparator.comparing(CloudListItemRespVO::getUpdateTime);
                default -> Comparator.comparing(CloudListItemRespVO::getCreateTime);
            };
            if ("desc".equalsIgnoreCase(sortOrder)) {
                comparator = comparator.reversed();
            }
            // 文件夹始终在前
            result = result.stream()
                    .sorted(Comparator.comparing((CloudListItemRespVO item) -> !"folder".equals(item.getType()))
                            .thenComparing(comparator))
                    .toList();
        }

        return new ArrayList<>(result);
    }

    @Override
    public List<CloudFileDO> getRecycleFiles(Integer spaceType, Long userId, Long deptId) {
        return cloudFileMapper.selectRecycleFiles(spaceType, userId, deptId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveFiles(List<Long> ids, Long targetFolderId) {
        // 1. 校验目标文件夹存在（如果不是根目录）
        String targetPath = "";
        if (targetFolderId != null) {
            CloudFolderDO targetFolder = cloudFolderMapper.selectById(targetFolderId);
            if (targetFolder == null) {
                throw exception(CLOUD_FOLDER_NOT_EXISTS);
            }
            targetPath = targetFolder.getPath();
        }

        // 2. 移动文件（使用 LambdaUpdateWrapper 以支持更新 null 值）
        for (Long id : ids) {
            CloudFileDO file = validateFileExists(id);
            String newPath = targetPath + "/" + file.getName();
            
            LambdaUpdateWrapper<CloudFileDO> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(CloudFileDO::getId, id)
                    .set(CloudFileDO::getFolderId, targetFolderId)
                    .set(CloudFileDO::getPath, newPath);
            cloudFileMapper.update(null, updateWrapper);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> copyFiles(List<Long> ids, Long targetFolderId, Long userId) {
        List<Long> newIds = new ArrayList<>();
        
        // 获取目标路径
        String targetPath = "";
        if (targetFolderId != null) {
            CloudFolderDO targetFolder = cloudFolderMapper.selectById(targetFolderId);
            if (targetFolder != null) {
                targetPath = targetFolder.getPath();
            }
        }

        for (Long id : ids) {
            CloudFileDO file = validateFileExists(id);
            
            // 复制文件记录（不复制实际文件）
            CloudFileDO newFile = new CloudFileDO();
            BeanUtils.copyProperties(file, newFile);
            newFile.setId(null);
            newFile.setFolderId(targetFolderId);
            newFile.setPath(targetPath + "/" + file.getName());
            newFile.setUserId(userId);
            
            cloudFileMapper.insert(newFile);
            newIds.add(newFile.getId());
        }
        
        return newIds;
    }

    @Override
    public List<CloudFileDO> searchFiles(String keyword, Integer spaceType, Long userId, Long deptId) {
        return cloudFileMapper.searchByName(keyword, spaceType, userId, deptId);
    }

    @Override
    public String getDownloadUrl(Long id) {
        CloudFileDO file = validateFileExists(id);
        // 生成预签名URL（有效期1小时）
        return fileService.presignGetUrl(file.getUrl(), 3600);
    }

    @Override
    public List<String> getDownloadUrls(List<Long> ids) {
        List<String> urls = new ArrayList<>();
        for (Long id : ids) {
            try {
                urls.add(getDownloadUrl(id));
            } catch (Exception e) {
                log.error("获取文件下载URL失败: {}", e.getMessage());
            }
        }
        return urls;
    }

    private CloudFileDO validateFileExists(Long id) {
        CloudFileDO file = cloudFileMapper.selectById(id);
        if (file == null) {
            throw exception(CLOUD_FILE_NOT_EXISTS);
        }
        return file;
    }

    private CloudListItemRespVO convertFolderToListItem(CloudFolderDO folder) {
        CloudListItemRespVO item = new CloudListItemRespVO();
        item.setId(folder.getId());
        item.setName(folder.getName());
        item.setType("folder");
        item.setParentId(folder.getParentId());
        item.setPath(folder.getPath());
        item.setSpaceType(folder.getSpaceType());
        item.setDeptId(folder.getDeptId());
        item.setUserId(folder.getUserId());
        item.setDeleted(folder.getDeleted());
        item.setDeletedTime(folder.getDeletedTime());
        item.setCreateTime(folder.getCreateTime());
        item.setUpdateTime(folder.getUpdateTime());
        
        // 检查是否有子项
        List<CloudFolderDO> children = cloudFolderMapper.selectByParentId(folder.getId(), null, null, null, false);
        Long fileCount = cloudFileMapper.selectCountByFolderId(folder.getId());
        item.setHasChildren(CollUtil.isNotEmpty(children) || (fileCount != null && fileCount > 0));
        item.setChildCount(children.size() + (fileCount != null ? fileCount.intValue() : 0));
        
        return item;
    }

    private CloudListItemRespVO convertFileToListItem(CloudFileDO file) {
        CloudListItemRespVO item = new CloudListItemRespVO();
        item.setId(file.getId());
        item.setName(file.getName());
        item.setType("file");
        item.setMimeType(file.getType());
        item.setExtension(file.getExtension());
        item.setSize(file.getSize());
        item.setUrl(file.getUrl());
        item.setParentId(file.getFolderId());
        item.setPath(file.getPath());
        item.setSpaceType(file.getSpaceType());
        item.setDeptId(file.getDeptId());
        item.setUserId(file.getUserId());
        item.setDeleted(file.getDeleted());
        item.setDeletedTime(file.getDeletedTime());
        item.setCreateTime(file.getCreateTime());
        item.setUpdateTime(file.getUpdateTime());
        return item;
    }

}
