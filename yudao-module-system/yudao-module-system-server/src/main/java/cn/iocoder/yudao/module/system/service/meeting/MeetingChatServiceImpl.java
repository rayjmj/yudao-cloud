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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.MEETING_CHAT_RATE_LIMIT;


/**
 * 在线会议会中聊天 Service 实现
 *
 * @author yudao
 */
@Service
public class MeetingChatServiceImpl implements MeetingChatService {

    /** 商业级：单用户每秒最多 5 条 */
    private static final int USER_RATE_LIMIT_PER_SEC = 5;
    /** 商业级：单会议每分钟最多 200 条 */
    private static final int MEETING_RATE_LIMIT_PER_MIN = 200;

    private final ConcurrentHashMap<String, AtomicInteger> userSecondCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicInteger> meetingMinuteCounts = new ConcurrentHashMap<>();

    @Resource
    private SystemMeetingChatMessageMapper chatMessageMapper;

    @Resource
    private MeetingService meetingService;

    @Resource
    private AdminUserService adminUserService;

    @Override
    public Long sendMessage(MeetingChatMessageReqVO reqVO, Long userId) {
        meetingService.getMeeting(reqVO.getMeetingId());
        checkChatRateLimit(reqVO.getMeetingId(), userId);
        AdminUserDO user = adminUserService.getUser(userId);
        String senderName = user != null ? (StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername()) : "User" + userId;

        String msgType = StringUtils.hasText(reqVO.getMsgType()) ? reqVO.getMsgType() : "TEXT";
        if (!"TEXT".equals(msgType) && !"EMOJI".equals(msgType) && !"IMAGE".equals(msgType) && !"FILE".equals(msgType)) {
            msgType = "TEXT";
        }

        String content = StringUtils.hasText(reqVO.getContent()) ? reqVO.getContent() : "";

        SystemMeetingChatMessageDO msg = SystemMeetingChatMessageDO.builder()
                .meetingId(reqVO.getMeetingId())
                .senderId(userId)
                .senderName(senderName)
                .targetUserId(reqVO.getTargetUserId())
                .content(content)
                .msgType(msgType)
                .attachmentUrl(reqVO.getAttachmentUrl())
                .attachmentName(reqVO.getAttachmentName())
                .attachmentSize(reqVO.getAttachmentSize())
                .attachmentMime(reqVO.getAttachmentMime())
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

    /** 商业级：聊天限流，单用户 5 条/秒，单会议 200 条/分钟 */
    private void checkChatRateLimit(Long meetingId, Long userId) {
        long nowSec = System.currentTimeMillis() / 1000;
        long nowMin = System.currentTimeMillis() / 60000;
        String userKey = "u:" + userId + ":" + nowSec;
        String meetingKey = "m:" + meetingId + ":" + nowMin;
        AtomicInteger userCnt = userSecondCounts.computeIfAbsent(userKey, k -> new AtomicInteger(0));
        AtomicInteger meetingCnt = meetingMinuteCounts.computeIfAbsent(meetingKey, k -> new AtomicInteger(0));
        int uc = userCnt.incrementAndGet();
        int mc = meetingCnt.incrementAndGet();
        if (uc > USER_RATE_LIMIT_PER_SEC || mc > MEETING_RATE_LIMIT_PER_MIN) {
            userCnt.decrementAndGet();
            meetingCnt.decrementAndGet();
            throw exception(MEETING_CHAT_RATE_LIMIT);
        }
    }
}
