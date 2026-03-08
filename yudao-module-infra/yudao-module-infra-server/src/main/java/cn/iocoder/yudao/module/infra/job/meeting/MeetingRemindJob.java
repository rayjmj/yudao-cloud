package cn.iocoder.yudao.module.infra.job.meeting;

import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.infra.dal.dataobject.meeting.MeetingBookingDO;
import cn.iocoder.yudao.module.infra.dal.mysql.meeting.MeetingBookingMapper;
import cn.iocoder.yudao.module.system.api.notify.NotifyMessageSendApi;
import cn.iocoder.yudao.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
import cn.iocoder.yudao.module.system.api.push.AppPushApi;
import cn.iocoder.yudao.module.system.api.push.PushCategoryConstants;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendReqDTO;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会议开始前提醒定时任务
 *
 * <p>每 5 分钟执行，查找 5–15 分钟内即将开始的会议，向预约人发送 App 推送</p>
 * <p>管理入口：基础设施 → 定时任务（handler_name = meetingRemindJob）</p>
 *
 * @author Itabashi
 */
@Component
@Slf4j
public class MeetingRemindJob {

    private static final String HANDLER_NAME = "meetingRemindJob";

    private static final String REDIS_KEY_PREFIX = "meeting_remind:";
    private static final Duration REDIS_TTL = Duration.ofMinutes(30);

    @Resource
    private MeetingBookingMapper meetingBookingMapper;

    @Resource
    private AppPushApi appPushApi;

    @Resource
    private NotifyMessageSendApi notifyMessageSendApi;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @XxlJob(HANDLER_NAME)
    @TenantIgnore
    public void execute() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = now.plusMinutes(5);
        LocalDateTime to = now.plusMinutes(16);
        List<MeetingBookingDO> list = meetingBookingMapper.selectListStartingBetween(from, to);
        if (list == null || list.isEmpty()) {
            return;
        }
        int sent = 0;
        for (MeetingBookingDO booking : list) {
            if (booking.getBookerId() == null) continue;
            String redisKey = REDIS_KEY_PREFIX + booking.getId();
            Boolean absent = stringRedisTemplate.opsForValue().setIfAbsent(redisKey, "1", REDIS_TTL);
            if (Boolean.FALSE.equals(absent)) {
                continue; // 已推送过，跳过
            }
            try {
                String meetingTitle = booking.getTitle() != null ? booking.getTitle() : "会议";
                int minutes = 10;
                Map<String, Object> notifyParams = new HashMap<>();
                notifyParams.put("meetingRoomId", booking.getRoomId());
                notifyParams.put("meetingBookingId", booking.getId());
                notifyParams.put("meetingTitle", meetingTitle);
                notifyParams.put("minutes", minutes);
                NotifySendSingleToUserReqDTO notifyReq = new NotifySendSingleToUserReqDTO();
                notifyReq.setUserId(booking.getBookerId());
                notifyReq.setTemplateCode("meeting_remind");
                notifyReq.setTemplateParams(notifyParams);
                notifyMessageSendApi.sendSingleMessageToAdmin(notifyReq).checkError();
            } catch (Exception e) {
                log.warn("[MeetingRemindJob] 会议提醒站内信失败 bookingId={}", booking.getId(), e);
            }
            try {
                Map<String, String> data = new HashMap<>();
                data.put("meetingRoomId", String.valueOf(booking.getRoomId()));
                data.put("meetingBookingId", String.valueOf(booking.getId()));
                AppPushSendReqDTO req = new AppPushSendReqDTO();
                req.setUserId(booking.getBookerId());
                req.setTitle("会议即将开始");
                req.setBody((booking.getTitle() != null ? booking.getTitle() : "会议") + " 即将在约 10 分钟后开始");
                req.setData(data);
                req.setCategory(PushCategoryConstants.MEETING_REMIND);
                appPushApi.sendPushToAdmin(req);
                sent++;
            } catch (Exception e) {
                log.warn("[MeetingRemindJob] 会议提醒推送失败 bookingId={}", booking.getId(), e);
                stringRedisTemplate.delete(redisKey); // 失败时删除 key，允许下次重试
            }
        }
        if (sent > 0) {
            log.info("[MeetingRemindJob] 发送会议提醒 {} 条", sent);
        }
    }
}
