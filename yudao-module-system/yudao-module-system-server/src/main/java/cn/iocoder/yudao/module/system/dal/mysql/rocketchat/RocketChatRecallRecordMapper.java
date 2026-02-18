package cn.iocoder.yudao.module.system.dal.mysql.rocketchat;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatRecallRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RocketChatRecallRecordMapper extends BaseMapperX<RocketChatRecallRecordDO> {

    /**
     * 按房间 ID 查询撤回记录（按撤回时间倒序）
     */
    default List<RocketChatRecallRecordDO> selectListByRoomId(String roomId) {
        return selectList(new LambdaQueryWrapperX<RocketChatRecallRecordDO>()
                .eq(RocketChatRecallRecordDO::getRoomId, roomId)
                .orderByDesc(RocketChatRecallRecordDO::getRecalledAt));
    }
}
