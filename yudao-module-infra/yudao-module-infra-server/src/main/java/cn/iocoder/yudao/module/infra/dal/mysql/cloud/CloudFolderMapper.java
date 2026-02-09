package cn.iocoder.yudao.module.infra.dal.mysql.cloud;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFolderDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 云盘文件夹 Mapper
 */
@Mapper
public interface CloudFolderMapper extends BaseMapperX<CloudFolderDO> {

    /**
     * 查询子文件夹列表
     */
    default List<CloudFolderDO> selectByParentId(Long parentId, Integer spaceType, Long userId, Long deptId, Boolean deleted) {
        LambdaQueryWrapperX<CloudFolderDO> wrapper = new LambdaQueryWrapperX<CloudFolderDO>();
        // parentId 为 null 时查询根目录，需要用 isNull
        if (parentId == null) {
            wrapper.isNull(CloudFolderDO::getParentId);
        } else {
            wrapper.eq(CloudFolderDO::getParentId, parentId);
        }
        return selectList(wrapper
                .eqIfPresent(CloudFolderDO::getSpaceType, spaceType)
                .eqIfPresent(CloudFolderDO::getUserId, userId)
                .eqIfPresent(CloudFolderDO::getDeptId, deptId)
                .eqIfPresent(CloudFolderDO::getDeleted, deleted)
                .orderByAsc(CloudFolderDO::getSort)
                .orderByDesc(CloudFolderDO::getId));
    }

    /**
     * 查询个人空间根文件夹
     */
    default List<CloudFolderDO> selectPersonalRootFolders(Long userId) {
        return selectList(new LambdaQueryWrapperX<CloudFolderDO>()
                .isNull(CloudFolderDO::getParentId)
                .eq(CloudFolderDO::getSpaceType, 1) // PERSONAL
                .eq(CloudFolderDO::getUserId, userId)
                .eq(CloudFolderDO::getDeleted, false)
                .orderByAsc(CloudFolderDO::getSort)
                .orderByDesc(CloudFolderDO::getId));
    }

    /**
     * 查询部门空间根文件夹
     */
    default List<CloudFolderDO> selectDeptRootFolders(Long deptId) {
        return selectList(new LambdaQueryWrapperX<CloudFolderDO>()
                .isNull(CloudFolderDO::getParentId)
                .eq(CloudFolderDO::getSpaceType, 2) // DEPARTMENT
                .eq(CloudFolderDO::getDeptId, deptId)
                .eq(CloudFolderDO::getDeleted, false)
                .orderByAsc(CloudFolderDO::getSort)
                .orderByDesc(CloudFolderDO::getId));
    }

    /**
     * 查询企业空间根文件夹
     */
    default List<CloudFolderDO> selectEnterpriseRootFolders() {
        return selectList(new LambdaQueryWrapperX<CloudFolderDO>()
                .isNull(CloudFolderDO::getParentId)
                .eq(CloudFolderDO::getSpaceType, 3) // ENTERPRISE
                .eq(CloudFolderDO::getDeleted, false)
                .orderByAsc(CloudFolderDO::getSort)
                .orderByDesc(CloudFolderDO::getId));
    }

    /**
     * 查询回收站文件夹
     */
    default List<CloudFolderDO> selectRecycleFolders(Integer spaceType, Long userId, Long deptId) {
        return selectList(new LambdaQueryWrapperX<CloudFolderDO>()
                .eqIfPresent(CloudFolderDO::getSpaceType, spaceType)
                .eqIfPresent(CloudFolderDO::getUserId, userId)
                .eqIfPresent(CloudFolderDO::getDeptId, deptId)
                .eq(CloudFolderDO::getDeleted, true)
                .orderByDesc(CloudFolderDO::getDeletedTime));
    }

    /**
     * 根据路径前缀查询
     */
    default List<CloudFolderDO> selectByPathPrefix(String pathPrefix) {
        return selectList(new LambdaQueryWrapperX<CloudFolderDO>()
                .likeRight(CloudFolderDO::getPath, pathPrefix));
    }

}
