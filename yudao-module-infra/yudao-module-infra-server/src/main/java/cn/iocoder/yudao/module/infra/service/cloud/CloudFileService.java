package cn.iocoder.yudao.module.infra.service.cloud;

import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudFileUploadReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudListItemRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.CloudListReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFileDO;

import java.util.List;

/**
 * 云盘文件 Service 接口
 */
public interface CloudFileService {

    /**
     * 上传文件
     *
     * @param uploadReqVO 上传信息
     * @param userId      当前用户ID
     * @return 文件信息
     */
    CloudFileDO uploadFile(CloudFileUploadReqVO uploadReqVO, Long userId) throws Exception;

    /**
     * 重命名文件
     *
     * @param id      文件ID
     * @param newName 新文件名
     */
    void renameFile(Long id, String newName);

    /**
     * 删除文件（移入回收站）
     *
     * @param id 编号
     */
    void deleteFile(Long id);

    /**
     * 批量删除文件（移入回收站）
     *
     * @param ids 编号列表
     */
    void deleteFileList(List<Long> ids);

    /**
     * 恢复文件（从回收站恢复）
     *
     * @param id 编号
     */
    void restoreFile(Long id);

    /**
     * 批量恢复文件
     *
     * @param ids 编号列表
     */
    void restoreFileList(List<Long> ids);

    /**
     * 彻底删除文件
     *
     * @param id 编号
     */
    void permanentDeleteFile(Long id);

    /**
     * 批量彻底删除文件
     *
     * @param ids 编号列表
     */
    void permanentDeleteFileList(List<Long> ids);

    /**
     * 获得文件
     *
     * @param id 编号
     * @return 文件
     */
    CloudFileDO getFile(Long id);

    /**
     * 获得文件列表
     *
     * @param folderId 文件夹ID
     * @return 文件列表
     */
    List<CloudFileDO> getFilesByFolder(Long folderId);

    /**
     * 获得文件列表（按空间类型过滤）
     *
     * @param folderId  文件夹ID
     * @param spaceType 空间类型
     * @param userId    用户ID（个人空间使用）
     * @param deptId    部门ID（部门空间使用）
     * @return 文件列表
     */
    List<CloudFileDO> getFilesByFolderAndSpace(Long folderId, Integer spaceType, Long userId, Long deptId);

    /**
     * 获得列表项（文件夹+文件）
     *
     * @param reqVO 查询条件
     * @param userId 用户ID
     * @return 列表项
     */
    List<CloudListItemRespVO> getListItems(CloudListReqVO reqVO, Long userId);

    /**
     * 获得回收站文件列表
     *
     * @param spaceType 空间类型
     * @param userId    用户ID
     * @param deptId    部门ID
     * @return 文件列表
     */
    List<CloudFileDO> getRecycleFiles(Integer spaceType, Long userId, Long deptId);

    /**
     * 移动文件
     *
     * @param ids            文件ID列表
     * @param targetFolderId 目标文件夹ID
     */
    void moveFiles(List<Long> ids, Long targetFolderId);

    /**
     * 复制文件
     *
     * @param ids            文件ID列表
     * @param targetFolderId 目标文件夹ID
     * @param userId         当前用户ID
     * @return 新文件ID列表
     */
    List<Long> copyFiles(List<Long> ids, Long targetFolderId, Long userId);

    /**
     * 搜索文件
     *
     * @param keyword   关键词
     * @param spaceType 空间类型
     * @param userId    用户ID
     * @param deptId    部门ID
     * @return 文件列表
     */
    List<CloudFileDO> searchFiles(String keyword, Integer spaceType, Long userId, Long deptId);

    /**
     * 获得文件下载URL
     *
     * @param id 文件ID
     * @return 下载URL
     */
    String getDownloadUrl(Long id);

    /**
     * 批量获得文件下载URL
     *
     * @param ids 文件ID列表
     * @return 下载URL列表
     */
    List<String> getDownloadUrls(List<Long> ids);

}
