package cn.iocoder.yudao.module.system.dal.mysql.meeting;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingChatMessageDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 在线会议会中聊天消息 Mapper
 *
 * @author yudao
 */
@Mapper
public interface SystemMeetingChatMessageMapper extends BaseMapperX<SystemMeetingChatMessageDO> {

    /**
     * 按会议ID查询消息
     * @param afterId null=获取最新 limit 条（按 id 升序返回）；非 null=获取 id 大于 afterId 的新消息（用于轮询）
     */
    default List<SystemMeetingChatMessageDO> selectByMeetingId(Long meetingId, Long tenantId, Long afterId, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 200);
        if (afterId != null && afterId > 0) {
            return selectList(new LambdaQueryWrapperX<SystemMeetingChatMessageDO>()
                    .eq(SystemMeetingChatMessageDO::getMeetingId, meetingId)
                    .eqIfPresent(SystemMeetingChatMessageDO::getTenantId, tenantId)
                    .gt(SystemMeetingChatMessageDO::getId, afterId)
                    .orderByAsc(SystemMeetingChatMessageDO::getId)
                    .last("LIMIT " + safeLimit));
        }
        List<SystemMeetingChatMessageDO> desc = selectList(new LambdaQueryWrapperX<SystemMeetingChatMessageDO>()
                .eq(SystemMeetingChatMessageDO::getMeetingId, meetingId)
                .eqIfPresent(SystemMeetingChatMessageDO::getTenantId, tenantId)
                .orderByDesc(SystemMeetingChatMessageDO::getId)
                .last("LIMIT " + safeLimit));
        java.util.Collections.reverse(desc);
        return desc;
    }

    /** 统计会议中某用户可见的、id 大于 lastId 的消息数（用于未读） */
    default long countUnreadForUser(Long meetingId, Long tenantId, Long userId, Long lastReadId) {
        LambdaQueryWrapper<SystemMeetingChatMessageDO> wrapper = new LambdaQueryWrapperX<SystemMeetingChatMessageDO>()
                .eq(SystemMeetingChatMessageDO::getMeetingId, meetingId)
                .eqIfPresent(SystemMeetingChatMessageDO::getTenantId, tenantId)
                .and(w -> w.isNull(SystemMeetingChatMessageDO::getTargetUserId)
                        .or().eq(SystemMeetingChatMessageDO::getTargetUserId, userId)
                        .or().eq(SystemMeetingChatMessageDO::getSenderId, userId));
        if (lastReadId != null && lastReadId > 0) {
            wrapper.gt(SystemMeetingChatMessageDO::getId, lastReadId);
        }
        return selectCount(wrapper);
    }
}
