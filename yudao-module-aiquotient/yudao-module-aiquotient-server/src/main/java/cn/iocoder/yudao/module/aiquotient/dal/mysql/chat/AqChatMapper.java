package cn.iocoder.yudao.module.aiquotient.dal.mysql.chat;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AqChatMapper extends BaseMapperX<AqChatDO> {

    default List<AqChatDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<AqChatDO>()
                .eq(AqChatDO::getUserId, userId)
                .orderByDesc(AqChatDO::getPinned)
                .orderByDesc(AqChatDO::getUpdateTime));
    }

    default List<AqChatDO> selectListByUserIdAndDatasourceId(Long userId, Long datasourceId) {
        return selectList(new LambdaQueryWrapperX<AqChatDO>()
                .eq(AqChatDO::getUserId, userId)
                .eqIfPresent(AqChatDO::getDatasourceId, datasourceId)
                .orderByDesc(AqChatDO::getPinned)
                .orderByDesc(AqChatDO::getUpdateTime));
    }

}
