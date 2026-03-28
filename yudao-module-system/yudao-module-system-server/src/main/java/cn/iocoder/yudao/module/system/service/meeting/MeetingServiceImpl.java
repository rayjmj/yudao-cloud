package cn.iocoder.yudao.module.system.service.meeting;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.system.controller.admin.meeting.vo.MeetingCreateReqVO;
import cn.iocoder.yudao.module.system.controller.admin.meeting.vo.MeetingUpdateReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingParticipantDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingRecordingDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingSummaryDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingTranscriptionDO;
import cn.iocoder.yudao.module.system.dal.mysql.meeting.SystemMeetingMapper;
import cn.iocoder.yudao.module.system.dal.mysql.meeting.SystemMeetingParticipantMapper;
import cn.iocoder.yudao.module.system.dal.mysql.meeting.SystemMeetingRecordingMapper;
import cn.iocoder.yudao.module.system.dal.mysql.meeting.SystemMeetingSummaryMapper;
import cn.iocoder.yudao.module.system.dal.mysql.meeting.SystemMeetingTranscriptionMapper;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
import cn.iocoder.yudao.module.infra.api.file.dto.FileUploadToPathReqDTO;
import cn.iocoder.yudao.module.system.api.notify.NotifyMessageSendApi;
import cn.iocoder.yudao.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
import cn.iocoder.yudao.module.system.api.push.AppPushApi;
import cn.iocoder.yudao.module.system.api.push.NotifyTemplatePushCategoryResolver;
import cn.iocoder.yudao.module.system.api.push.PushCategoryConstants;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendReqDTO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.service.livekit.LiveKitEgressService;
import cn.iocoder.yudao.module.system.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.system.framework.livekit.config.LiveKitProperties;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import cn.iocoder.yudao.module.ai.util.AiUtils;
import cn.iocoder.yudao.module.system.service.livekit.LiveKitRoomService;
import cn.iocoder.yudao.module.system.service.livekit.LiveKitTokenService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;

@Service
@Slf4j
public class MeetingServiceImpl implements MeetingService {

    @Resource
    private SystemMeetingMapper meetingMapper;

    @Resource
    private SystemMeetingParticipantMapper participantMapper;

    @Resource
    private SystemMeetingTranscriptionMapper transcriptionMapper;

    @Resource
    private SystemMeetingSummaryMapper summaryMapper;

    @Resource
    private LiveKitTokenService liveKitTokenService;

    @Resource
    private LiveKitProperties liveKitProperties;

    @Resource
    private LiveKitRoomService liveKitRoomService;

    @Resource
    private LiveKitEgressService liveKitEgressService;

    @Resource
    private SystemMeetingRecordingMapper recordingMapper;

    @Autowired(required = false)
    private cn.iocoder.yudao.module.ai.service.model.AiModelService aiModelService;

    @Resource
    private NotifyMessageSendApi notifyMessageSendApi;

    @Resource
    private AppPushApi appPushApi;

    @Resource
    private AdminUserService adminUserService;

    @Resource
    private FileApi fileApi;

    private static final String TRANSCRIPTION_PATH_PREFIX = "meeting-transcriptions/";
    private static final String SUMMARY_PATH_PREFIX = "meeting-summaries/";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMeeting(MeetingCreateReqVO reqVO, Long organizerId) {
        String roomName = generateRoomName();

        SystemMeetingDO meeting = SystemMeetingDO.builder()
                .title(reqVO.getTitle())
                .description(reqVO.getDescription())
                .organizerId(organizerId)
                .startTime(reqVO.getStartTime())
                .endTime(reqVO.getEndTime())
                .status("SCHEDULED")
                .roomName(roomName)
                .imConversationId(reqVO.getImConversationId())
                .imConversationRid(reqVO.getImConversationRid())
                .isRecurring(reqVO.getIsRecurring() != null ? reqVO.getIsRecurring() : false)
                .recurrenceRule(reqVO.getRecurrenceRule())
                .extra(reqVO.getExtra())
                .build();
        meeting.setTenantId(TenantContextHolder.getTenantId());
        meetingMapper.insert(meeting);

        List<MeetingCreateReqVO.ParticipantVO> participants = reqVO.getParticipants();
        if (!CollectionUtils.isEmpty(participants)) {
            boolean hasOrganizer = participants.stream().anyMatch(p -> p.getUserId().equals(organizerId));
            if (!hasOrganizer) {
                saveParticipant(meeting.getId(), organizerId, "HOST", null);
            }
            for (MeetingCreateReqVO.ParticipantVO p : participants) {
                String role = StringUtils.hasText(p.getRole()) ? p.getRole() : "ATTENDEE";
                if (p.getUserId().equals(organizerId)) {
                    role = "HOST";
                }
                saveParticipant(meeting.getId(), p.getUserId(), role, p.getLanguagePref());
            }
        } else {
            saveParticipant(meeting.getId(), organizerId, "HOST", null);
        }

        // 给参与人（排除发起人）发送站内信 + App 推送
        sendMeetingInviteNotify(meeting.getId(), meeting.getTitle(), organizerId,
                participants != null ? participants : Collections.emptyList());

        log.info("[Meeting] created id={} title={} room={}", meeting.getId(), meeting.getTitle(), roomName);
        return meeting.getId();
    }

    /**
     * 发送会议邀请站内信和 App 推送给参与人（排除发起人）
     */
    private void sendMeetingInviteNotify(Long meetingId, String title, Long organizerId,
                                        List<MeetingCreateReqVO.ParticipantVO> participants) {
        if (CollectionUtils.isEmpty(participants)) {
            return;
        }
        List<Long> userIds = participants.stream()
                .map(MeetingCreateReqVO.ParticipantVO::getUserId)
                .filter(id -> !id.equals(organizerId))
                .toList();
        if (userIds.isEmpty()) {
            return;
        }
        sendMeetingInviteNotifyForUserIds(meetingId, title, organizerId, userIds);
    }

    /**
     * 给指定用户列表发送会议邀请站内信和 App 推送
     */
    private void sendMeetingInviteNotifyForUserIds(Long meetingId, String title, Long inviterId,
                                                   List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        String inviterName = "有人";
        AdminUserDO inviter = adminUserService.getUser(inviterId);
        if (inviter != null) {
            inviterName = StringUtils.hasText(inviter.getNickname()) ? inviter.getNickname() : inviter.getUsername();
        }
        String meetingTitle = StringUtils.hasText(title) ? title : "会议";

        Map<String, Object> templateParams = new HashMap<>();
        templateParams.put("meetingId", meetingId);
        templateParams.put("inviterName", inviterName);
        templateParams.put("title", meetingTitle);

        for (Long userId : userIds) {
            try {
                NotifySendSingleToUserReqDTO req = new NotifySendSingleToUserReqDTO();
                req.setUserId(userId);
                req.setTemplateCode("meeting_invite");
                req.setTemplateParams(templateParams);
                notifyMessageSendApi.sendSingleMessageToAdmin(req).checkError();
                sendMeetingInvitePush(userId, meetingTitle, inviterName, meetingId);
            } catch (Exception e) {
                log.warn("[Meeting] sendMeetingInviteNotify failed userId={} meetingId={}", userId, meetingId, e);
            }
        }
    }

    private void sendMeetingInvitePush(Long userId, String meetingTitle, String inviterName, Long meetingId) {
        try {
            Map<String, String> data = new HashMap<>();
            data.put("meetingId", String.valueOf(meetingId));
            AppPushSendReqDTO pushReq = new AppPushSendReqDTO();
            pushReq.setUserId(userId);
            pushReq.setTitle("会议邀请");
            pushReq.setBody(inviterName + " 邀请你参加会议：" + meetingTitle);
            pushReq.setData(data);
            pushReq.setCategory(NotifyTemplatePushCategoryResolver.getCategoryByTemplateCode("meeting_invite"));
            if (pushReq.getCategory() == null) {
                pushReq.setCategory(PushCategoryConstants.MEETING_REMIND);
            }
            appPushApi.sendPushToAdmin(pushReq).checkError();
        } catch (Exception e) {
            log.debug("[Meeting] sendMeetingInvitePush failed userId={}", userId, e);
        }
    }

    private void saveParticipant(Long meetingId, Long userId, String role, String languagePref) {
        SystemMeetingParticipantDO p = SystemMeetingParticipantDO.builder()
                .meetingId(meetingId)
                .userId(userId)
                .role(role)
                .inviteStatus("INVITED")
                .joinStatus("NOT_JOINED")
                .languagePref(languagePref)
                .build();
        p.setTenantId(TenantContextHolder.getTenantId());
        participantMapper.insert(p);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMeeting(MeetingUpdateReqVO reqVO, Long userId) {
        SystemMeetingDO meeting = getMeetingOrThrow(reqVO.getId());
        if (!meeting.getOrganizerId().equals(userId)) {
            throw exception(ErrorCodeConstants.MEETING_NOT_ORGANIZER);
        }
        if ("CANCELLED".equals(meeting.getStatus())) {
            throw exception(ErrorCodeConstants.MEETING_ALREADY_CANCELLED);
        }
        if ("ENDED".equals(meeting.getStatus())) {
            throw exception(ErrorCodeConstants.MEETING_ALREADY_ENDED);
        }
        if (StringUtils.hasText(reqVO.getTitle())) {
            meeting.setTitle(reqVO.getTitle());
        }
        if (reqVO.getDescription() != null) {
            meeting.setDescription(reqVO.getDescription());
        }
        if (reqVO.getStartTime() != null) {
            meeting.setStartTime(reqVO.getStartTime());
        }
        if (reqVO.getEndTime() != null) {
            meeting.setEndTime(reqVO.getEndTime());
        }
        if (reqVO.getExtra() != null) {
            meeting.setExtra(reqVO.getExtra());
        }
        meetingMapper.updateById(meeting);
        log.info("[Meeting] updated id={}", meeting.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelMeeting(Long meetingId, Long userId) {
        SystemMeetingDO meeting = getMeetingOrThrow(meetingId);
        if (!meeting.getOrganizerId().equals(userId)) {
            throw exception(ErrorCodeConstants.MEETING_NOT_ORGANIZER);
        }
        if ("CANCELLED".equals(meeting.getStatus())) {
            return;
        }
        meeting.setStatus("CANCELLED");
        meetingMapper.updateById(meeting);
        log.info("[Meeting] cancelled id={}", meetingId);
    }

    @Override
    public SystemMeetingDO getMeeting(Long meetingId) {
        return getMeetingOrThrow(meetingId);
    }

    @Override
    public SystemMeetingDO getMeetingByRoomName(String roomName) {
        if (!StringUtils.hasText(roomName) || !roomName.startsWith("meet-")) {
            return null;
        }
        return meetingMapper.selectByRoomName(roomName);
    }

    @Override
    public List<SystemMeetingDO> getMyMeetings(Long userId, String status, String from, String to) {
        Long tenantId = TenantContextHolder.getTenantId();
        List<SystemMeetingParticipantDO> participations = participantMapper.selectList(
            new LambdaQueryWrapperX<SystemMeetingParticipantDO>()
                .eq(SystemMeetingParticipantDO::getUserId, userId)
                .eqIfPresent(SystemMeetingParticipantDO::getTenantId, tenantId)
        );
        if (CollectionUtils.isEmpty(participations)) {
            return Collections.emptyList();
        }
        List<Long> meetingIds = participations.stream()
                .map(SystemMeetingParticipantDO::getMeetingId)
                .distinct()
                .toList();

        LambdaQueryWrapperX<SystemMeetingDO> wrapper = new LambdaQueryWrapperX<SystemMeetingDO>()
                .in(SystemMeetingDO::getId, meetingIds)
                .eqIfPresent(SystemMeetingDO::getStatus, status)
                .orderByDesc(SystemMeetingDO::getStartTime);

        if (StringUtils.hasText(from)) {
            wrapper.ge(SystemMeetingDO::getStartTime, LocalDateTime.parse(from, DateTimeFormatter.ISO_DATE_TIME));
        }
        if (StringUtils.hasText(to)) {
            wrapper.le(SystemMeetingDO::getStartTime, LocalDateTime.parse(to, DateTimeFormatter.ISO_DATE_TIME));
        }

        return meetingMapper.selectList(wrapper);
    }

    @Override
    public List<SystemMeetingDO> getMeetingsByConversation(Long conversationId) {
        return meetingMapper.selectList(
                new LambdaQueryWrapperX<SystemMeetingDO>()
                        .eq(SystemMeetingDO::getImConversationId, conversationId)
                        .orderByDesc(SystemMeetingDO::getStartTime)
        );
    }

    @Override
    public List<SystemMeetingDO> getMeetingsByConversationRid(String conversationRid) {
        if (!StringUtils.hasText(conversationRid)) {
            return Collections.emptyList();
        }
        return meetingMapper.selectList(
                new LambdaQueryWrapperX<SystemMeetingDO>()
                        .eq(SystemMeetingDO::getImConversationRid, conversationRid)
                        .orderByDesc(SystemMeetingDO::getStartTime)
        );
    }

    @Override
    public String generateMeetingToken(Long meetingId, Long userId, String languagePref) {
        SystemMeetingDO meeting = getMeetingOrThrow(meetingId);
        if ("CANCELLED".equals(meeting.getStatus())) {
            throw exception(ErrorCodeConstants.MEETING_ALREADY_CANCELLED);
        }

        SystemMeetingParticipantDO participant = participantMapper.selectByMeetingIdAndUserId(meetingId, userId);
        if (participant == null) {
            throw exception(ErrorCodeConstants.MEETING_NOT_PARTICIPANT);
        }

        if ("SCHEDULED".equals(meeting.getStatus())) {
            meeting.setStatus("ONGOING");
            meetingMapper.updateById(meeting);
        }

        participant.setJoinStatus("JOINED");
        if (StringUtils.hasText(languagePref)) {
            participant.setLanguagePref(languagePref);
        }
        participantMapper.updateById(participant);

        String identity = "admin:" + userId;
        String token = liveKitTokenService.createJoinToken(
                meeting.getRoomName(),
                identity,
                4 * 60 * 60,
                true,
                true,
                true
        );

        log.info("[Meeting] token generated meetingId={} userId={} room={}", meetingId, userId, meeting.getRoomName());
        return token;
    }

    @Override
    public String refreshMeetingToken(Long meetingId, Long userId) {
        SystemMeetingDO meeting = getMeetingOrThrow(meetingId);
        if ("CANCELLED".equals(meeting.getStatus())) {
            throw exception(ErrorCodeConstants.MEETING_ALREADY_CANCELLED);
        }

        SystemMeetingParticipantDO participant = participantMapper.selectByMeetingIdAndUserId(meetingId, userId);
        if (participant == null) {
            throw exception(ErrorCodeConstants.MEETING_NOT_PARTICIPANT);
        }

        // 仅生成新 Token，不修改会议/参与者状态
        String identity = "admin:" + userId;
        String token = liveKitTokenService.createJoinToken(
                meeting.getRoomName(),
                identity,
                4 * 60 * 60,
                true,
                true,
                true
        );

        log.info("[Meeting] token refreshed meetingId={} userId={} room={}", meetingId, userId, meeting.getRoomName());
        return token;
    }

    @Override
    public void saveTranscription(Long meetingId, Long speakerId, String speakerName, String language,
                                  LocalDateTime startTime, LocalDateTime endTime,
                                  String textOriginal, String textMainLang, Integer segmentIndex, String extra) {
        SystemMeetingDO meeting = getMeetingOrThrow(meetingId);
        SystemMeetingTranscriptionDO trans = SystemMeetingTranscriptionDO.builder()
                .meetingId(meetingId)
                .roomName(meeting.getRoomName())
                .speakerId(speakerId)
                .speakerName(speakerName)
                .language(language)
                .startTime(startTime)
                .endTime(endTime)
                .textOriginal(textOriginal)
                .textMainLang(textMainLang)
                .segmentIndex(segmentIndex)
                .extra(extra)
                .build();
        trans.setTenantId(TenantContextHolder.getTenantId());
        transcriptionMapper.insert(trans);
    }

    @Override
    public List<SystemMeetingTranscriptionDO> getTranscriptions(Long meetingId, String language) {
        getMeetingOrThrow(meetingId);
        Long tenantId = TenantContextHolder.getTenantId();
        String path = TRANSCRIPTION_PATH_PREFIX + tenantId + "/" + meetingId + "/content.json";
        try {
            byte[] content = fileApi.getFileContentByPath(path).getData();
            if (content != null && content.length > 0) {
                List<SystemMeetingTranscriptionDO> all = parseTranscriptionsFromJson(content, meetingId);
                if (StringUtils.hasText(language)) {
                    all.removeIf(t -> !language.equals(t.getLanguage()));
                }
                return all;
            }
        } catch (Exception e) {
            log.debug("[Meeting] no cloud transcription meetingId={} path={}", meetingId, path);
        }
        if (StringUtils.hasText(language)) {
            return transcriptionMapper.selectList(
                new LambdaQueryWrapperX<SystemMeetingTranscriptionDO>()
                    .eq(SystemMeetingTranscriptionDO::getMeetingId, meetingId)
                    .eq(SystemMeetingTranscriptionDO::getLanguage, language)
                    .eqIfPresent(SystemMeetingTranscriptionDO::getTenantId, tenantId)
                    .orderByAsc(SystemMeetingTranscriptionDO::getSegmentIndex)
            );
        }
        return transcriptionMapper.selectByMeetingIdAndTenantId(meetingId, tenantId);
    }

    private List<SystemMeetingTranscriptionDO> parseTranscriptionsFromJson(byte[] content, Long meetingId) {
        List<Map<String, Object>> list = JsonUtils.parseObject(
                new String(content, java.nio.charset.StandardCharsets.UTF_8),
                new TypeReference<List<Map<String, Object>>>() {});
        if (list == null) return Collections.emptyList();
        List<SystemMeetingTranscriptionDO> result = new java.util.ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            Map<String, Object> m = list.get(i);
            SystemMeetingTranscriptionDO d = new SystemMeetingTranscriptionDO();
            d.setId((long) (i + 1));
            d.setMeetingId(meetingId);
            d.setSpeakerId(m.get("speakerId") != null ? ((Number) m.get("speakerId")).longValue() : null);
            d.setSpeakerName((String) m.get("speakerName"));
            d.setLanguage((String) m.get("language"));
            d.setStartTime(m.get("startTime") != null ? LocalDateTime.parse(m.get("startTime").toString()) : null);
            d.setEndTime(m.get("endTime") != null ? LocalDateTime.parse(m.get("endTime").toString()) : null);
            d.setTextOriginal((String) m.get("textOriginal"));
            d.setTextMainLang((String) m.get("textMainLang"));
            d.setSegmentIndex(m.get("segmentIndex") != null ? ((Number) m.get("segmentIndex")).intValue() : i);
            result.add(d);
        }
        return result;
    }

    private void exportTranscriptionsToCloud(Long meetingId, Long tenantId) {
        List<SystemMeetingTranscriptionDO> list = transcriptionMapper.selectByMeetingIdAndTenantId(meetingId, tenantId);
        if (CollectionUtils.isEmpty(list)) return;
        try {
            List<Map<String, Object>> payload = new java.util.ArrayList<>(list.size());
            for (SystemMeetingTranscriptionDO t : list) {
                Map<String, Object> m = new HashMap<>();
                m.put("speakerId", t.getSpeakerId());
                m.put("speakerName", t.getSpeakerName());
                m.put("language", t.getLanguage());
                m.put("startTime", t.getStartTime() != null ? t.getStartTime().toString() : null);
                m.put("endTime", t.getEndTime() != null ? t.getEndTime().toString() : null);
                m.put("textOriginal", t.getTextOriginal());
                m.put("textMainLang", t.getTextMainLang());
                m.put("segmentIndex", t.getSegmentIndex());
                payload.add(m);
            }
            String path = TRANSCRIPTION_PATH_PREFIX + tenantId + "/" + meetingId + "/content.json";
            String json = JsonUtils.toJsonString(payload);
            FileUploadToPathReqDTO req = new FileUploadToPathReqDTO();
            req.setPath(path);
            req.setContent(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            req.setType("application/json");
            fileApi.uploadToPath(req).getCheckedData();
            transcriptionMapper.delete(new LambdaQueryWrapperX<SystemMeetingTranscriptionDO>()
                    .eq(SystemMeetingTranscriptionDO::getMeetingId, meetingId));
            log.info("[Meeting] exported transcriptions to cloud meetingId={} segments={}", meetingId, list.size());
        } catch (Exception e) {
            log.error("[Meeting] failed to export transcriptions to cloud meetingId={}", meetingId, e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateSummary(Long meetingId, String language) {
        SystemMeetingDO meeting = getMeetingOrThrow(meetingId);
        Long tenantId = TenantContextHolder.getTenantId();

        List<SystemMeetingTranscriptionDO> transcriptions = getTranscriptions(meetingId, null);
        if (CollectionUtils.isEmpty(transcriptions)) {
            log.warn("[Meeting] no transcriptions for meetingId={}, generating empty summary", meetingId);
        }

        // 构建转写文本（用于 LLM 或兜底）
        StringBuilder transcriptText = new StringBuilder();
        if (transcriptions != null) {
            for (SystemMeetingTranscriptionDO t : transcriptions) {
                transcriptText.append("[").append(t.getSpeakerName()).append("] ")
                        .append(t.getTextOriginal()).append("\n");
            }
        }

        String summaryText;
        String decisionsText = null;
        String actionItemsText = null;
        String generatedBy = "system";

        // 尝试使用 LLM 生成纪要（若 AI 模块可用且配置了默认模型）
        if (aiModelService != null && transcriptText.length() > 0) {
            try {
                var model = aiModelService.getRequiredDefaultModel(
                        cn.iocoder.yudao.module.ai.enums.model.AiModelTypeEnum.CHAT.getType());
                ChatModel chatModel = aiModelService.getChatModel(model.getId());
                String prompt = buildSummaryPrompt(meeting.getTitle(), transcriptText.toString(), language);
                var response = chatModel.call(new Prompt(
                        new SystemMessage("你是一个专业的会议纪要助手。请根据会议转写内容生成结构化纪要，使用 JSON 格式。"),
                        new UserMessage(prompt)));
                String content = AiUtils.getChatResponseContent(response);
                var parsed = parseSummaryFromLLM(content);
                if (parsed != null) {
                    summaryText = parsed.summary;
                    decisionsText = parsed.decisions;
                    actionItemsText = parsed.actionItems;
                    generatedBy = "llm:" + model.getModel();
                } else {
                    summaryText = buildFallbackSummary(meeting.getTitle(), transcriptions, transcriptText);
                }
            } catch (Exception e) {
                log.warn("[Meeting] LLM summary failed meetingId={}, fallback to simple: {}", meetingId, e.getMessage());
                summaryText = buildFallbackSummary(meeting.getTitle(), transcriptions, transcriptText);
            }
        } else {
            summaryText = buildFallbackSummary(meeting.getTitle(), transcriptions, transcriptText);
        }

        String lang = StringUtils.hasText(language) ? language : "zh-CN";
        LocalDateTime generatedAt = LocalDateTime.now();
        try {
            String path = SUMMARY_PATH_PREFIX + tenantId + "/" + meetingId + ".json";
            List<Map<String, Object>> summaries = fetchSummariesArrayFromCloud(path);
            Map<String, Object> entry = new HashMap<>();
            entry.put("language", lang);
            entry.put("summary", summaryText);
            entry.put("decisions", decisionsText);
            entry.put("actionItems", actionItemsText);
            entry.put("generatedBy", generatedBy);
            entry.put("generatedAt", generatedAt.toString());
            int idx = -1;
            for (int i = 0; i < summaries.size(); i++) {
                if (lang.equals(summaries.get(i).get("language"))) {
                    idx = i;
                    break;
                }
            }
            if (idx >= 0) summaries.set(idx, entry);
            else summaries.add(entry);
            FileUploadToPathReqDTO req = new FileUploadToPathReqDTO();
            req.setPath(path);
            req.setContent(JsonUtils.toJsonString(summaries).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            req.setType("application/json");
            fileApi.uploadToPath(req).getCheckedData();
            log.info("[Meeting] summary saved to cloud meetingId={} lang={} by={}", meetingId, lang, generatedBy);
        } catch (Exception e) {
            log.error("[Meeting] failed to save summary to cloud, fallback to DB meetingId={}", meetingId, e);
            SystemMeetingSummaryDO summary = SystemMeetingSummaryDO.builder()
                    .meetingId(meetingId)
                    .language(lang)
                    .summary(summaryText)
                    .decisions(decisionsText)
                    .actionItems(actionItemsText)
                    .generatedBy(generatedBy)
                    .generatedAt(generatedAt)
                    .build();
            summary.setTenantId(tenantId);
            summaryMapper.insert(summary);
        }
    }

    private static final String SUMMARY_PROMPT = """
        请根据以下会议转写内容生成纪要，以 JSON 格式返回，包含三个字段：
        - summary: 会议整体摘要（200字以内）
        - decisions: 会议决议列表（每条一行，如无则留空字符串）
        - actionItems: 行动项列表（每条格式：负责人 - 事项，如无则留空字符串）

        会议主题：%s
        转写内容：
        %s

        请直接返回 JSON，不要其他说明。""";

    private String buildSummaryPrompt(String title, String transcript, String lang) {
        return String.format(SUMMARY_PROMPT, title, transcript);
    }

    private record SummaryResult(String summary, String decisions, String actionItems) {}

    private SummaryResult parseSummaryFromLLM(String content) {
        if (content == null || content.isBlank()) return null;
        try {
            String json = content.trim();
            if (json.startsWith("```")) {
                int start = json.indexOf("{"), end = json.lastIndexOf("}");
                if (start >= 0 && end > start) json = json.substring(start, end + 1);
            }
            JsonNode node = JsonUtils.parseTree(json);
            if (node == null) return null;
            String summary = node.has("summary") ? node.get("summary").asText("") : "";
            String decisions = node.has("decisions") ? node.get("decisions").asText("") : "";
            String actionItems = node.has("actionItems") ? node.get("actionItems").asText("") : "";
            if (summary.isBlank()) return null;
            return new SummaryResult(summary, decisions.isEmpty() ? null : decisions,
                    actionItems.isEmpty() ? null : actionItems);
        } catch (Exception e) {
            return null;
        }
    }

    private String buildFallbackSummary(String title, List<SystemMeetingTranscriptionDO> transcriptions,
                                        StringBuilder transcriptText) {
        int count = transcriptions != null ? transcriptions.size() : 0;
        String preview = transcriptText.length() > 200 ? transcriptText.substring(0, 200) + "..." : transcriptText.toString();
        return "会议「" + title + "」的自动纪要。共 " + count + " 条转写记录。" + preview;
    }

    private List<Map<String, Object>> fetchSummariesArrayFromCloud(String path) {
        try {
            byte[] content = fileApi.getFileContentByPath(path).getData();
            if (content != null && content.length > 0) {
                List<Map<String, Object>> list = JsonUtils.parseObject(
                        new String(content, java.nio.charset.StandardCharsets.UTF_8),
                        new TypeReference<List<Map<String, Object>>>() {});
                return list != null ? list : new java.util.ArrayList<>();
            }
        } catch (Exception e) {
            log.debug("[Meeting] no cloud summaries path={}", path);
        }
        return new java.util.ArrayList<>();
    }

    @Override
    public List<SystemMeetingSummaryDO> getSummaries(Long meetingId, String language) {
        getMeetingOrThrow(meetingId);
        Long tenantId = TenantContextHolder.getTenantId();
        String path = SUMMARY_PATH_PREFIX + tenantId + "/" + meetingId + ".json";
        try {
            List<Map<String, Object>> summaries = fetchSummariesArrayFromCloud(path);
            if (!summaries.isEmpty()) {
                List<SystemMeetingSummaryDO> result = new java.util.ArrayList<>();
                for (Map<String, Object> m : summaries) {
                    String lang = (String) m.get("language");
                    if (StringUtils.hasText(language) && !language.equals(lang)) continue;
                    SystemMeetingSummaryDO s = mapToSummaryDO(m, meetingId);
                    if (s != null) result.add(s);
                }
                if (!result.isEmpty()) {
                    result.sort((a, b) -> (b.getGeneratedAt() != null && a.getGeneratedAt() != null)
                            ? b.getGeneratedAt().compareTo(a.getGeneratedAt()) : 0);
                    return result;
                }
            }
        } catch (Exception e) {
            log.debug("[Meeting] no cloud summaries meetingId={} path={}", meetingId, path);
        }
        if (StringUtils.hasText(language)) {
            return summaryMapper.selectList(
                new LambdaQueryWrapperX<SystemMeetingSummaryDO>()
                    .eq(SystemMeetingSummaryDO::getMeetingId, meetingId)
                    .eq(SystemMeetingSummaryDO::getLanguage, language)
                    .eqIfPresent(SystemMeetingSummaryDO::getTenantId, tenantId)
                    .orderByDesc(SystemMeetingSummaryDO::getGeneratedAt)
            );
        }
        return summaryMapper.selectByMeetingIdAndTenantId(meetingId, tenantId);
    }

    private SystemMeetingSummaryDO mapToSummaryDO(Map<String, Object> m, Long meetingId) {
        if (m == null) return null;
        SystemMeetingSummaryDO d = new SystemMeetingSummaryDO();
        d.setMeetingId(meetingId);
        d.setLanguage((String) m.get("language"));
        d.setSummary((String) m.get("summary"));
        d.setDecisions((String) m.get("decisions"));
        d.setActionItems((String) m.get("actionItems"));
        d.setGeneratedBy((String) m.get("generatedBy"));
        d.setGeneratedAt(m.get("generatedAt") != null ? LocalDateTime.parse(m.get("generatedAt").toString()) : null);
        return d;
    }

    @Override
    public List<SystemMeetingParticipantDO> getParticipants(Long meetingId) {
        getMeetingOrThrow(meetingId);
        Long tenantId = TenantContextHolder.getTenantId();
        return participantMapper.selectByMeetingIdAndTenantId(meetingId, tenantId);
    }

    @Override
    public cn.iocoder.yudao.framework.common.pojo.PageResult<SystemMeetingParticipantDO> getParticipantsPage(Long meetingId, cn.iocoder.yudao.framework.common.pojo.PageParam pageParam) {
        getMeetingOrThrow(meetingId);
        Long tenantId = TenantContextHolder.getTenantId();
        return participantMapper.selectPageByMeetingId(meetingId, tenantId, pageParam);
    }

    @Override
    public void muteParticipant(Long meetingId, String participantIdentity, Long operatorUserId) {
        SystemMeetingDO meeting = getMeetingOrThrow(meetingId);
        if (!meeting.getOrganizerId().equals(operatorUserId)) {
            throw exception(ErrorCodeConstants.MEETING_NOT_ORGANIZER);
        }
        liveKitRoomService.muteParticipant(meeting.getRoomName(), participantIdentity);
    }

    @Override
    public void removeParticipant(Long meetingId, String participantIdentity, Long operatorUserId) {
        SystemMeetingDO meeting = getMeetingOrThrow(meetingId);
        if (!meeting.getOrganizerId().equals(operatorUserId)) {
            throw exception(ErrorCodeConstants.MEETING_NOT_ORGANIZER);
        }
        liveKitRoomService.removeParticipant(meeting.getRoomName(), participantIdentity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void leaveMeeting(Long meetingId, Long userId) {
        SystemMeetingDO meeting = getMeetingOrThrow(meetingId);
        if ("CANCELLED".equals(meeting.getStatus()) || "ENDED".equals(meeting.getStatus())) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        SystemMeetingParticipantDO participant = participantMapper.selectByMeetingIdAndUserIdAndTenantId(
                meetingId, userId, tenantId);
        if (participant != null) {
            participant.setJoinStatus("LEFT");
            participantMapper.updateById(participant);
        }
        List<SystemMeetingParticipantDO> joined = participantMapper.selectList(
                new LambdaQueryWrapperX<SystemMeetingParticipantDO>()
                        .eq(SystemMeetingParticipantDO::getMeetingId, meetingId)
                        .eq(SystemMeetingParticipantDO::getJoinStatus, "JOINED"));
        if (CollectionUtils.isEmpty(joined)) {
            meeting.setStatus("ENDED");
            meetingMapper.updateById(meeting);
            log.info("[Meeting] auto-ended meetingId={} (last participant left)", meetingId);
            exportTranscriptionsToCloud(meetingId, tenantId);
        }
        log.info("[Meeting] leave meetingId={} userId={}", meetingId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void inviteParticipants(Long meetingId, List<Long> userIds, Long operatorUserId) {
        SystemMeetingDO meeting = getMeetingOrThrow(meetingId);
        if (!meeting.getOrganizerId().equals(operatorUserId)) {
            throw exception(ErrorCodeConstants.MEETING_NOT_ORGANIZER);
        }
        if ("CANCELLED".equals(meeting.getStatus())) {
            throw exception(ErrorCodeConstants.MEETING_ALREADY_CANCELLED);
        }
        if ("ENDED".equals(meeting.getStatus())) {
            throw exception(ErrorCodeConstants.MEETING_ALREADY_ENDED);
        }
        Long tenantId = TenantContextHolder.getTenantId();
        List<Long> newlyInvited = new java.util.ArrayList<>(userIds.size());
        for (Long userId : userIds) {
            if (participantMapper.selectByMeetingIdAndUserIdAndTenantId(meetingId, userId, tenantId) != null) {
                continue;
            }
            saveParticipant(meetingId, userId, "ATTENDEE", null);
            newlyInvited.add(userId);
        }
        if (!newlyInvited.isEmpty()) {
            sendMeetingInviteNotifyForUserIds(meetingId, meeting.getTitle(), operatorUserId, newlyInvited);
        }
        log.info("[Meeting] invited participants meetingId={} userIds={}", meetingId, userIds);
    }

    private SystemMeetingDO getMeetingOrThrow(Long meetingId) {
        Long tenantId = TenantContextHolder.getTenantId();
        SystemMeetingDO meeting = meetingMapper.selectByIdAndTenantId(meetingId, tenantId);
        if (meeting == null) {
            throw exception(ErrorCodeConstants.MEETING_NOT_EXISTS);
        }
        return meeting;
    }

    private String generateRoomName() {
        String ts = String.valueOf(System.currentTimeMillis());
        String rand = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return "meet-" + ts + "-" + rand;
    }

    @Override
    public String startRecording(Long meetingId, Long userId) {
        SystemMeetingDO meeting = getMeetingOrThrow(meetingId);
        if (!meeting.getOrganizerId().equals(userId)) {
            throw exception(ErrorCodeConstants.MEETING_NOT_ORGANIZER);
        }
        Long tenantId = TenantContextHolder.getTenantId();
        SystemMeetingRecordingDO running = recordingMapper.selectRunningByMeetingId(meetingId, tenantId);
        if (running != null) {
            throw exception(ErrorCodeConstants.MEETING_RECORDING_EGRESS_FAIL, "该会议已有录制任务进行中");
        }
        String egressId = liveKitEgressService.startRoomCompositeEgress(
                meeting.getRoomName(), meetingId, tenantId);
        SystemMeetingRecordingDO rec = SystemMeetingRecordingDO.builder()
                .meetingId(meetingId)
                .egressId(egressId)
                .status("STARTING")
                .build();
        rec.setTenantId(tenantId);
        recordingMapper.insert(rec);
        log.info("[Meeting] recording started meetingId={} egressId={}", meetingId, egressId);
        return egressId;
    }

    @Override
    public void stopRecording(Long meetingId, String egressId, Long userId) {
        SystemMeetingDO meeting = getMeetingOrThrow(meetingId);
        if (!meeting.getOrganizerId().equals(userId)) {
            throw exception(ErrorCodeConstants.MEETING_NOT_ORGANIZER);
        }
        liveKitEgressService.stopEgress(egressId);
        Long tenantId = TenantContextHolder.getTenantId();
        SystemMeetingRecordingDO rec = recordingMapper.selectByEgressId(egressId);
        if (rec != null && meetingId.equals(rec.getMeetingId())) {
            rec.setStatus("ENDING");
            recordingMapper.updateById(rec);
        }
        log.info("[Meeting] recording stopped meetingId={} egressId={}", meetingId, egressId);
    }

    @Override
    public MeetingService.RecordingStatus getRecordingStatus(Long meetingId) {
        getMeetingOrThrow(meetingId);
        Long tenantId = TenantContextHolder.getTenantId();
        SystemMeetingRecordingDO running = recordingMapper.selectRunningByMeetingId(meetingId, tenantId);
        if (running == null) {
            return new MeetingService.RecordingStatus(null, false, null);
        }
        LiveKitEgressService.EgressInfo info = liveKitEgressService.getEgressInfo(running.getEgressId());
        if (!info.running() && StringUtils.hasText(info.fileUrl())) {
            running.setStatus("COMPLETED");
            running.setFileUrl(info.fileUrl());
            recordingMapper.updateById(running);
        } else if (!info.running()) {
            running.setStatus("COMPLETED");
            recordingMapper.updateById(running);
        }
        return new MeetingService.RecordingStatus(
                running.getEgressId(),
                info.running(),
                StringUtils.hasText(running.getFileUrl()) ? running.getFileUrl() : info.fileUrl());
    }

    @Override
    public List<SystemMeetingRecordingDO> getMeetingRecordings(Long meetingId) {
        getMeetingOrThrow(meetingId);
        Long tenantId = TenantContextHolder.getTenantId();
        return recordingMapper.selectByMeetingIdAndTenantId(meetingId, tenantId);
    }
}
