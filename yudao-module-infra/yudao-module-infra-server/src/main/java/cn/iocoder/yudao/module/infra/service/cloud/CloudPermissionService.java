package cn.iocoder.yudao.module.infra.service.cloud;

import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.permission.CloudFolderPermissionSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderPermissionDO;

import java.util.List;
import java.util.Set;

/**
 * 云盘文件夹权限 Service 接口
 */
public interface CloudPermissionService {

    /**
     * 创建权限配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPermission(CloudFolderPermissionSaveReqVO createReqVO);

    /**
     * 批量创建权限配置
     *
     * @param createReqVOs 创建信息列表
     * @return 编号列表
     */
    List<Long> createPermissionList(List<CloudFolderPermissionSaveReqVO> createReqVOs);

    /**
     * 更新权限配置
     *
     * @param updateReqVO 更新信息
     */
    void updatePermission(CloudFolderPermissionSaveReqVO updateReqVO);

    /**
     * 删除权限配置
     *
     * @param id 编号
     */
    void deletePermission(Long id);

    /**
     * 批量删除权限配置
     *
     * @param ids 编号列表
     */
    void deletePermissionList(List<Long> ids);

    /**
     * 删除文件夹的所有权限配置
     *
     * @param folderId 文件夹ID
     */
    void deletePermissionsByFolder(Long folderId);

    /**
     * 获得权限配置
     *
     * @param id 编号
     * @return 权限配置
     */
    CloudFolderPermissionDO getPermission(Long id);

    /**
     * 获得文件夹的权限配置列表
     *
     * @param folderId 文件夹ID
     * @return 权限配置列表
     */
    List<CloudFolderPermissionDO> getPermissionsByFolder(Long folderId);

    /**
     * 获取用户对文件夹的最高权限级别
     *
     * @param folderId 文件夹ID
     * @param userId   用户ID
     * @param roleIds  用户角色ID列表
     * @param deptId   用户部门ID
     * @return 权限级别，null表示无权限
     */
    Integer getUserPermissionLevel(Long folderId, Long userId, Set<Long> roleIds, Long deptId);

    /**
     * 检查用户是否有指定权限
     *
     * @param folderId       文件夹ID
     * @param userId         用户ID
     * @param roleIds        用户角色ID列表
     * @param deptId         用户部门ID
     * @param requiredLevel  要求的权限级别
     * @return 是否有权限
     */
    boolean hasPermission(Long folderId, Long userId, Set<Long> roleIds, Long deptId, Integer requiredLevel);

    /**
     * 获取用户有权限的文件夹ID列表
     *
     * @param userId  用户ID
     * @param roleIds 用户角色ID列表
     * @param deptId  用户部门ID
     * @return 文件夹ID列表
     */
    List<Long> getUserAccessibleFolderIds(Long userId, Set<Long> roleIds, Long deptId);

    /**
     * 检查用户是否可查看
     */
    boolean canView(Long folderId, Long userId, Set<Long> roleIds, Long deptId);

    /**
     * 检查用户是否可上传
     */
    boolean canUpload(Long folderId, Long userId, Set<Long> roleIds, Long deptId);

    /**
     * 检查用户是否可编辑
     */
    boolean canEdit(Long folderId, Long userId, Set<Long> roleIds, Long deptId);

    /**
     * 检查用户是否可管理
     */
    boolean canManage(Long folderId, Long userId, Set<Long> roleIds, Long deptId);

    /**
     * 获取文件夹的指定可见用户ID列表
     *
     * @param folderId 文件夹ID
     * @return 用户ID列表
     */
    List<Long> getFolderVisibleUserIds(Long folderId);

    /**
     * 设置文件夹的指定可见用户
     *
     * @param folderId 文件夹ID
     * @param userIds  用户ID列表
     */
    void setFolderVisibleUsers(Long folderId, List<Long> userIds);

    /**
     * 检查用户是否有权访问文件夹（基于可见范围）
     *
     * @param folderId 文件夹ID
     * @param userId   用户ID
     * @param deptId   用户部门ID
     * @return 是否有权访问
     */
    boolean canAccessFolder(Long folderId, Long userId, Long deptId);

}
