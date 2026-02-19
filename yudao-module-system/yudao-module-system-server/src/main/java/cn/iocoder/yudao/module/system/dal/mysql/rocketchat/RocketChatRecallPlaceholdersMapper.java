package cn.iocoder.yudao.module.system.dal.mysql.rocketchat;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatRecallPlaceholdersDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RocketChatRecallPlaceholdersMapper extends BaseMapperX<RocketChatRecallPlaceholdersDO> {

    default RocketChatRecallPlaceholdersDO selectByUserId(Long userId) {
        return selectOne(new LambdaQueryWrapperX<RocketChatRecallPlaceholdersDO>()
                .eq(RocketChatRecallPlaceholdersDO::getUserId, userId));
    }
}
