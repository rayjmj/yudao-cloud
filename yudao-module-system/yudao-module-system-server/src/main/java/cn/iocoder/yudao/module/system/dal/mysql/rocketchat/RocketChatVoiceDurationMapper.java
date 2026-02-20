package cn.iocoder.yudao.module.system.dal.mysql.rocketchat;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatVoiceDurationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RocketChatVoiceDurationMapper extends BaseMapperX<RocketChatVoiceDurationDO> {

    default List<RocketChatVoiceDurationDO> selectListByMessageIds(List<String> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return List.of();
        }
        return selectList(RocketChatVoiceDurationDO::getMessageId, messageIds);
    }
}
