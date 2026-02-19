package cn.iocoder.yudao.module.system.dal.mysql.rocketchat;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatHiddenRoomsDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RocketChatHiddenRoomsMapper extends BaseMapperX<RocketChatHiddenRoomsDO> {

    default RocketChatHiddenRoomsDO selectByUserId(Long userId) {
        return selectOne(new LambdaQueryWrapperX<RocketChatHiddenRoomsDO>()
                .eq(RocketChatHiddenRoomsDO::getUserId, userId));
    }
}
