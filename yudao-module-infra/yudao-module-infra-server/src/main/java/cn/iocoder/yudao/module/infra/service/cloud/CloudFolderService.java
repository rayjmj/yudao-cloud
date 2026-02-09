package cn.iocoder.yudao.module.infra.service.cloud;

import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder.CloudFolderSaveReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder.CloudFolderTreeRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderDO;

import java.util.List;

/**
 * 云盘文件夹 Service 接口
 */
public interface CloudFolderService {

    /**
     * 创建文件夹
     *
     * @param createReqVO 创建信息
     * @param userId      当前用户ID
     * @return 编号
     */
    Long createFolder(CloudFolderSaveReqVO createReqVO, Long userId);

    /**
     * 更新文件夹
     *
     * @param updateReqVO 更新信息
     */
    void updateFolder(CloudFolderSaveReqVO updateReqVO);

    /**
     * 删除文件夹（移入回收站）
     *
     * @param id 编号
     */
    void deleteFolder(Long id);

    /**
     * 批量删除文件夹（移入回收站）
     *
     * @param ids 编号列表
     */
    void deleteFolderList(List<Long> ids);

    /**
     * 恢复文件夹（从回收站恢复）
     *
     * @param id 编号
     */
    void restoreFolder(Long id);

    /**
     * 批量恢复文件夹
     *
     * @param ids 编号列表
     */
    void restoreFolderList(List<Long> ids);

    /**
     * 彻底删除文件夹
     *
     * @param id 编号
     */
    void permanentDeleteFolder(Long id);

    /**
     * 批量彻底删除文件夹
     *
     * @param ids 编号列表
     */
    void permanentDeleteFolderList(List<Long> ids);

    /**
     * 获得文件夹
     *
     * @param id 编号
     * @return 文件夹
     */
    CloudFolderDO getFolder(Long id);

    /**
     * 获得子文件夹列表
     *
     * @param parentId  父文件夹ID
     * @param spaceType 空间类型
     * @param userId    用户ID（个人空间用）
     * @param deptId    部门ID（部门空间用）
     * @return 文件夹列表
     */
    List<CloudFolderDO> getChildFolders(Long parentId, Integer spaceType, Long userId, Long deptId);

    /**
     * 获得文件夹树
     *
     * @param spaceType 空间类型
     * @param userId    用户ID（个人空间用）
     * @param deptId    部门ID（部门空间用）
     * @return 文件夹树
     */
    List<CloudFolderTreeRespVO> getFolderTree(Integer spaceType, Long userId, Long deptId);

    /**
     * 获得回收站文件夹列表
     *
     * @param spaceType 空间类型
     * @param userId    用户ID
     * @param deptId    部门ID
     * @return 文件夹列表
     */
    List<CloudFolderDO> getRecycleFolders(Integer spaceType, Long userId, Long deptId);

    /**
     * 移动文件夹
     *
     * @param id             文件夹ID
     * @param targetFolderId 目标文件夹ID
     */
    void moveFolder(Long id, Long targetFolderId);

    /**
     * 复制文件夹
     *
     * @param id             文件夹ID
     * @param targetFolderId 目标文件夹ID
     * @param userId         当前用户ID
     * @return 新文件夹ID
     */
    Long copyFolder(Long id, Long targetFolderId, Long userId);

    /**
     * 清空回收站
     *
     * @param spaceType 空间类型
     * @param userId    用户ID
     * @param deptId    部门ID
     */
    void clearRecycleBin(Integer spaceType, Long userId, Long deptId);

    /**
     * 更新文件夹权限
     *
     * @param folderId       文件夹ID
     * @param visibleScope   可见范围
     * @param visibleUserIds 可见用户ID列表
     */
    void updateFolderPermission(Long folderId, Integer visibleScope, List<Long> visibleUserIds);

    /**
     * 计算文件夹大小（包含所有子文件夹内的文件）
     *
     * @param folderId 文件夹ID
     * @return 文件夹总大小（字节）
     */
    Long calculateFolderSize(Long folderId);

}
