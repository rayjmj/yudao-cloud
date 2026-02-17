package cn.iocoder.yudao.module.system.dal.mysql.rocketchat;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatGroupAnnouncementDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RocketChatGroupAnnouncementMapper extends BaseMapperX<RocketChatGroupAnnouncementDO> {

    default RocketChatGroupAnnouncementDO selectByRoomId(String roomId) {
        return selectOne(RocketChatGroupAnnouncementDO::getRoomId, roomId);
    }
}
