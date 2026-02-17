package cn.iocoder.yudao.module.system.dal.mysql.rocketchat;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatGroupDisplayNameDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.stream.Collectors;

@Mapper
public interface RocketChatGroupDisplayNameMapper extends BaseMapperX<RocketChatGroupDisplayNameDO> {

    default RocketChatGroupDisplayNameDO selectByRoomId(String roomId) {
        return selectOne(RocketChatGroupDisplayNameDO::getRoomId, roomId);
    }

    /** 按 roomId 列表批量查询，返回 roomId -> displayName */
    default java.util.Map<String, String> selectDisplayNamesByRoomIds(List<String> roomIds) {
        if (roomIds == null || roomIds.isEmpty()) return java.util.Map.of();
        List<RocketChatGroupDisplayNameDO> list = selectList(
                new LambdaQueryWrapperX<RocketChatGroupDisplayNameDO>()
                        .in(RocketChatGroupDisplayNameDO::getRoomId, roomIds));
        return list.stream().collect(Collectors.toMap(RocketChatGroupDisplayNameDO::getRoomId, RocketChatGroupDisplayNameDO::getDisplayName, (a, b) -> a));
    }
}
