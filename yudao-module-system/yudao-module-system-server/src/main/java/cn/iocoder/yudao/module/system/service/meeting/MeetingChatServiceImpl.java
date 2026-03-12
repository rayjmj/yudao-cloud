package cn.iocoder.yudao.module.system.service.meeting;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.system.controller.admin.meeting.vo.MeetingChatMessageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingChatMessageDO;
import cn.iocoder.yudao.module.system.dal.mysql.meeting.SystemMeetingChatMessageMapper;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;


/**
 * 在线会议会中聊天 Service 实现
 *
 * @author yudao
 */
@Service
public class MeetingChatServiceImpl implements MeetingChatService {

    @Resource
    private SystemMeetingChatMessageMapper chatMessageMapper;

    @Resource
    private MeetingService meetingService;

    @Resource
    private AdminUserService adminUserService;

    @Override
    public Long sendMessage(MeetingChatMessageReqVO reqVO, Long userId) {
        meetingService.getMeeting(reqVO.getMeetingId());
        AdminUserDO user = adminUserService.getUser(userId);
        String senderName = user != null ? (StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername()) : "User" + userId;

        String msgType = StringUtils.hasText(reqVO.getMsgType()) ? reqVO.getMsgType() : "TEXT";
        if (!"TEXT".equals(msgType) && !"EMOJI".equals(msgType) && !"IMAGE".equals(msgType)) {
            msgType = "TEXT";
        }

        SystemMeetingChatMessageDO msg = SystemMeetingChatMessageDO.builder()
                .meetingId(reqVO.getMeetingId())
                .senderId(userId)
                .senderName(senderName)
                .targetUserId(reqVO.getTargetUserId())
                .content(reqVO.getContent())
                .msgType(msgType)
                .build();
        msg.setTenantId(TenantContextHolder.getTenantId());
        chatMessageMapper.insert(msg);
        return msg.getId();
    }

    @Override
    public List<SystemMeetingChatMessageDO> getMessages(Long meetingId, Long userId, Long afterId, int limit) {
        meetingService.getMeeting(meetingId);
        Long tenantId = TenantContextHolder.getTenantId();
        List<SystemMeetingChatMessageDO> list = chatMessageMapper.selectByMeetingId(meetingId, tenantId, afterId, limit);
        return list.stream()
                .filter(m -> isVisibleToUser(m, userId))
                .collect(Collectors.toList());
    }

    /** 消息对当前用户是否可见：群发 或 私聊收件人 或 发送者本人 */
    private boolean isVisibleToUser(SystemMeetingChatMessageDO m, Long userId) {
        if (m.getTargetUserId() == null) return true;
        return m.getTargetUserId().equals(userId) || m.getSenderId().equals(userId);
    }
}
