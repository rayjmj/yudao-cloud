package cn.iocoder.yudao.module.system.service.meeting;

import cn.iocoder.yudao.module.system.controller.admin.meeting.vo.MeetingChatMessageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingChatMessageDO;

import java.util.List;

/**
 * 在线会议会中聊天 Service
 *
 * @author yudao
 */
public interface MeetingChatService {

    /**
     * 发送会议聊天消息
     *
     * @param reqVO  请求
     * @param userId 当前用户ID
     * @return 消息ID
     */
    Long sendMessage(MeetingChatMessageReqVO reqVO, Long userId);

    /**
     * 获取会议聊天消息列表（分页，afterId 为上一批最后一条的 id）
     *
     * @param meetingId 会议ID
     * @param userId    当前用户ID（用于过滤私聊可见性）
     * @param afterId   在此 id 之后的消息，null 表示从最新开始
     * @param limit     条数限制
     * @return 消息列表（按 id 升序）
     */
    List<SystemMeetingChatMessageDO> getMessages(Long meetingId, Long userId, Long afterId, int limit);
}
