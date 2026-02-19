package cn.iocoder.yudao.module.system.dal.mysql.rocketchat;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatUserDraftsDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RocketChatUserDraftsMapper extends BaseMapperX<RocketChatUserDraftsDO> {

    default RocketChatUserDraftsDO selectByUserId(Long userId) {
        return selectOne(new LambdaQueryWrapperX<RocketChatUserDraftsDO>()
                .eq(RocketChatUserDraftsDO::getUserId, userId));
    }
}
