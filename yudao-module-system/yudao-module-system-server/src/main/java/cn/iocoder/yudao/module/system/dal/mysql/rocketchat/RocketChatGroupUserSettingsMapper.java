package cn.iocoder.yudao.module.system.dal.mysql.rocketchat;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatGroupUserSettingsDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RocketChatGroupUserSettingsMapper extends BaseMapperX<RocketChatGroupUserSettingsDO> {

    default RocketChatGroupUserSettingsDO selectByUserIdAndRoomId(Long userId, String roomId) {
        return selectOne(new LambdaQueryWrapperX<RocketChatGroupUserSettingsDO>()
                .eq(RocketChatGroupUserSettingsDO::getUserId, userId)
                .eq(RocketChatGroupUserSettingsDO::getRoomId, roomId));
    }

    default List<RocketChatGroupUserSettingsDO> selectListByUserIdAndRoomIds(Long userId, List<String> roomIds) {
        if (roomIds == null || roomIds.isEmpty()) return List.of();
        return selectList(new LambdaQueryWrapperX<RocketChatGroupUserSettingsDO>()
                .eq(RocketChatGroupUserSettingsDO::getUserId, userId)
                .in(RocketChatGroupUserSettingsDO::getRoomId, roomIds));
    }
}
