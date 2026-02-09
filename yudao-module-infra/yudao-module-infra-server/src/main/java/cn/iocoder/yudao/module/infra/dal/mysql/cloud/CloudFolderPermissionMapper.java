package cn.iocoder.yudao.module.infra.dal.mysql.cloud;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderPermissionDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 云盘文件夹权限 Mapper
 */
@Mapper
public interface CloudFolderPermissionMapper extends BaseMapperX<CloudFolderPermissionDO> {

    /**
     * 查询文件夹的所有权限配置
     */
    default List<CloudFolderPermissionDO> selectByFolderId(Long folderId) {
        return selectList(new LambdaQueryWrapperX<CloudFolderPermissionDO>()
                .eq(CloudFolderPermissionDO::getFolderId, folderId)
                .orderByDesc(CloudFolderPermissionDO::getId));
    }

    /**
     * 查询用户对文件夹的权限
     */
    default CloudFolderPermissionDO selectByFolderAndUser(Long folderId, Long userId) {
        return selectOne(new LambdaQueryWrapperX<CloudFolderPermissionDO>()
                .eq(CloudFolderPermissionDO::getFolderId, folderId)
                .eq(CloudFolderPermissionDO::getTargetType, 1) // USER
                .eq(CloudFolderPermissionDO::getTargetId, userId));
    }

    /**
     * 查询角色对文件夹的权限
     */
    default CloudFolderPermissionDO selectByFolderAndRole(Long folderId, Long roleId) {
        return selectOne(new LambdaQueryWrapperX<CloudFolderPermissionDO>()
                .eq(CloudFolderPermissionDO::getFolderId, folderId)
                .eq(CloudFolderPermissionDO::getTargetType, 2) // ROLE
                .eq(CloudFolderPermissionDO::getTargetId, roleId));
    }

    /**
     * 查询部门对文件夹的权限
     */
    default CloudFolderPermissionDO selectByFolderAndDept(Long folderId, Long deptId) {
        return selectOne(new LambdaQueryWrapperX<CloudFolderPermissionDO>()
                .eq(CloudFolderPermissionDO::getFolderId, folderId)
                .eq(CloudFolderPermissionDO::getTargetType, 3) // DEPARTMENT
                .eq(CloudFolderPermissionDO::getTargetId, deptId));
    }

    /**
     * 查询用户在多个角色下对文件夹的权限
     */
    default List<CloudFolderPermissionDO> selectByFolderAndRoles(Long folderId, Collection<Long> roleIds) {
        return selectList(new LambdaQueryWrapperX<CloudFolderPermissionDO>()
                .eq(CloudFolderPermissionDO::getFolderId, folderId)
                .eq(CloudFolderPermissionDO::getTargetType, 2) // ROLE
                .in(CloudFolderPermissionDO::getTargetId, roleIds));
    }

    /**
     * 查询用户有权限的所有文件夹
     */
    default List<CloudFolderPermissionDO> selectByTargetUser(Long userId) {
        return selectList(new LambdaQueryWrapperX<CloudFolderPermissionDO>()
                .eq(CloudFolderPermissionDO::getTargetType, 1) // USER
                .eq(CloudFolderPermissionDO::getTargetId, userId));
    }

    /**
     * 查询角色有权限的所有文件夹
     */
    default List<CloudFolderPermissionDO> selectByTargetRoles(Collection<Long> roleIds) {
        return selectList(new LambdaQueryWrapperX<CloudFolderPermissionDO>()
                .eq(CloudFolderPermissionDO::getTargetType, 2) // ROLE
                .in(CloudFolderPermissionDO::getTargetId, roleIds));
    }

    /**
     * 查询部门有权限的所有文件夹
     */
    default List<CloudFolderPermissionDO> selectByTargetDept(Long deptId) {
        return selectList(new LambdaQueryWrapperX<CloudFolderPermissionDO>()
                .eq(CloudFolderPermissionDO::getTargetType, 3) // DEPARTMENT
                .eq(CloudFolderPermissionDO::getTargetId, deptId));
    }

    /**
     * 删除文件夹的所有权限（物理删除）
     */
    @Delete("DELETE FROM infra_cloud_folder_permission WHERE folder_id = #{folderId}")
    void deleteByFolderId(@Param("folderId") Long folderId);

    /**
     * 删除特定权限配置（物理删除）
     */
    @Delete("DELETE FROM infra_cloud_folder_permission WHERE folder_id = #{folderId} AND target_type = #{targetType} AND target_id = #{targetId}")
    void deleteByFolderAndTarget(@Param("folderId") Long folderId, @Param("targetType") Integer targetType, @Param("targetId") Long targetId);

    /**
     * 删除文件夹的指定类型权限（物理删除）
     */
    @Delete("DELETE FROM infra_cloud_folder_permission WHERE folder_id = #{folderId} AND target_type = #{targetType}")
    void deleteByFolderAndTargetType(@Param("folderId") Long folderId, @Param("targetType") Integer targetType);

}
