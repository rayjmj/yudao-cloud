package cn.iocoder.yudao.module.system.dal.mysql.rocketchat;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatUserDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RocketChatUserMapper extends BaseMapperX<RocketChatUserDO> {

    default RocketChatUserDO selectByUserIdAndUserType(Long userId, Integer userType) {
        return selectOne(new LambdaQueryWrapperX<RocketChatUserDO>()
                .eq(RocketChatUserDO::getUserId, userId)
                .eq(RocketChatUserDO::getUserType, userType));
    }
}
