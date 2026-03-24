package cn.iocoder.yudao.module.infra.dal.mysql.cloud;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudShareDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 云盘分享 Mapper
 */
@Mapper
public interface CloudShareMapper extends BaseMapperX<CloudShareDO> {

    /**
     * 根据分享码查询
     */
    default CloudShareDO selectByShareCode(String shareCode) {
        return selectOne(CloudShareDO::getShareCode, shareCode);
    }

    /**
     * 查询用户的分享列表
     */
    default List<CloudShareDO> selectByCreatorUserId(Long creatorUserId) {
        return selectList(new LambdaQueryWrapperX<CloudShareDO>()
                .eq(CloudShareDO::getCreatorUserId, creatorUserId)
                .orderByDesc(CloudShareDO::getId));
    }

    /**
     * 根据状态查询用户的分享
     */
    default List<CloudShareDO> selectByCreatorAndStatus(Long creatorUserId, Integer status) {
        return selectList(new LambdaQueryWrapperX<CloudShareDO>()
                .eqIfPresent(CloudShareDO::getCreatorUserId, creatorUserId)
                .eqIfPresent(CloudShareDO::getStatus, status)
                .orderByDesc(CloudShareDO::getId));
    }

    /**
     * 查询资源的分享记录
     */
    default List<CloudShareDO> selectByResource(Integer resourceType, Long resourceId) {
        return selectList(new LambdaQueryWrapperX<CloudShareDO>()
                .eq(CloudShareDO::getResourceType, resourceType)
                .eq(CloudShareDO::getResourceId, resourceId)
                .orderByDesc(CloudShareDO::getId));
    }

    /**
     * 查询有效的分享
     */
    default CloudShareDO selectActiveByShareCode(String shareCode) {
        return selectOne(new LambdaQueryWrapperX<CloudShareDO>()
                .eq(CloudShareDO::getShareCode, shareCode)
                .eq(CloudShareDO::getStatus, 1)); // ACTIVE
    }

    /**
     * 分页查询用户分享
     */
    default PageResult<CloudShareDO> selectPageByCreator(Long creatorUserId, Integer status,
                                                          Integer spaceType,
                                                          Integer pageNo, Integer pageSize) {
        return selectPage(new cn.iocoder.yudao.framework.common.pojo.PageParam() {{
            setPageNo(pageNo);
            setPageSize(pageSize);
        }}, new LambdaQueryWrapperX<CloudShareDO>()
                .eq(CloudShareDO::getCreatorUserId, creatorUserId)
                .eqIfPresent(CloudShareDO::getStatus, status)
                .eqIfPresent(CloudShareDO::getSpaceType, spaceType)
                .orderByDesc(CloudShareDO::getId));
    }

}
