package cn.iocoder.yudao.module.infra.dal.mysql.cloud;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFileDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Objects;

/**
 * 云盘文件 Mapper
 */
@Mapper
public interface CloudFileMapper extends BaseMapperX<CloudFileDO> {

    /**
     * 查询文件夹下的文件列表
     */
    default List<CloudFileDO> selectByFolderId(Long folderId, Boolean deleted) {
        return selectList(new LambdaQueryWrapperX<CloudFileDO>()
                .eqIfPresent(CloudFileDO::getFolderId, folderId)
                .eqIfPresent(CloudFileDO::getDeleted, deleted)
                .orderByDesc(CloudFileDO::getId));
    }

    /**
     * 查询文件夹下的文件列表（按空间类型过滤）
     */
    default List<CloudFileDO> selectByFolderAndSpace(Long folderId, Integer spaceType, Long userId, Long deptId) {
        LambdaQueryWrapperX<CloudFileDO> wrapper = new LambdaQueryWrapperX<CloudFileDO>()
                .eq(CloudFileDO::getDeleted, false)
                .eq(CloudFileDO::getSpaceType, spaceType);
        
        // 根据空间类型添加不同的过滤条件
        if (Objects.equals(spaceType, 1)) { // PERSONAL
            wrapper.eqIfPresent(CloudFileDO::getUserId, userId);
        } else if (Objects.equals(spaceType, 2)) { // DEPARTMENT
            wrapper.eqIfPresent(CloudFileDO::getDeptId, deptId);
        }
        // ENTERPRISE(3) 不需要额外过滤
        
        // 文件夹过滤
        if (folderId == null) {
            wrapper.isNull(CloudFileDO::getFolderId);
        } else {
            wrapper.eq(CloudFileDO::getFolderId, folderId);
        }
        
        return selectList(wrapper.orderByDesc(CloudFileDO::getId));
    }

    /**
     * 查询个人空间根目录文件
     */
    default List<CloudFileDO> selectPersonalRootFiles(Long userId) {
        return selectList(new LambdaQueryWrapperX<CloudFileDO>()
                .isNull(CloudFileDO::getFolderId)
                .eq(CloudFileDO::getSpaceType, 1) // PERSONAL
                .eq(CloudFileDO::getUserId, userId)
                .eq(CloudFileDO::getDeleted, false)
                .orderByDesc(CloudFileDO::getId));
    }

    /**
     * 查询部门空间根目录文件
     */
    default List<CloudFileDO> selectDeptRootFiles(Long deptId) {
        return selectList(new LambdaQueryWrapperX<CloudFileDO>()
                .isNull(CloudFileDO::getFolderId)
                .eq(CloudFileDO::getSpaceType, 2) // DEPARTMENT
                .eq(CloudFileDO::getDeptId, deptId)
                .eq(CloudFileDO::getDeleted, false)
                .orderByDesc(CloudFileDO::getId));
    }

    /**
     * 查询企业空间根目录文件
     */
    default List<CloudFileDO> selectEnterpriseRootFiles() {
        return selectList(new LambdaQueryWrapperX<CloudFileDO>()
                .isNull(CloudFileDO::getFolderId)
                .eq(CloudFileDO::getSpaceType, 3) // ENTERPRISE
                .eq(CloudFileDO::getDeleted, false)
                .orderByDesc(CloudFileDO::getId));
    }

    /**
     * 查询回收站文件
     */
    default List<CloudFileDO> selectRecycleFiles(Integer spaceType, Long userId, Long deptId) {
        return selectList(new LambdaQueryWrapperX<CloudFileDO>()
                .eqIfPresent(CloudFileDO::getSpaceType, spaceType)
                .eqIfPresent(CloudFileDO::getUserId, userId)
                .eqIfPresent(CloudFileDO::getDeptId, deptId)
                .eq(CloudFileDO::getDeleted, true)
                .orderByDesc(CloudFileDO::getDeletedTime));
    }

    /**
     * 按文件类型查询
     */
    default List<CloudFileDO> selectByType(String type, Integer spaceType, Long userId, Long deptId) {
        return selectList(new LambdaQueryWrapperX<CloudFileDO>()
                .likeIfPresent(CloudFileDO::getType, type)
                .eqIfPresent(CloudFileDO::getSpaceType, spaceType)
                .eqIfPresent(CloudFileDO::getUserId, userId)
                .eqIfPresent(CloudFileDO::getDeptId, deptId)
                .eq(CloudFileDO::getDeleted, false)
                .orderByDesc(CloudFileDO::getId));
    }

    /**
     * 搜索文件
     */
    default List<CloudFileDO> searchByName(String keyword, Integer spaceType, Long userId, Long deptId) {
        return selectList(new LambdaQueryWrapperX<CloudFileDO>()
                .likeIfPresent(CloudFileDO::getName, keyword)
                .eqIfPresent(CloudFileDO::getSpaceType, spaceType)
                .eqIfPresent(CloudFileDO::getUserId, userId)
                .eqIfPresent(CloudFileDO::getDeptId, deptId)
                .eq(CloudFileDO::getDeleted, false)
                .orderByDesc(CloudFileDO::getId));
    }

    /**
     * 统计文件夹下的文件数量
     */
    default Long selectCountByFolderId(Long folderId) {
        return selectCount(new LambdaQueryWrapperX<CloudFileDO>()
                .eq(CloudFileDO::getFolderId, folderId)
                .eq(CloudFileDO::getDeleted, false));
    }

    /**
     * 统计空间使用量
     */
    default Long selectSumSizeBySpace(Integer spaceType, Long userId, Long deptId) {
        // 这个方法需要自定义SQL，这里返回null，由Service层实现
        return null;
    }

}
