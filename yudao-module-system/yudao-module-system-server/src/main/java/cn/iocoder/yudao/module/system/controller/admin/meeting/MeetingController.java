package cn.iocoder.yudao.module.system.controller.admin.meeting;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.meeting.vo.*;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingParticipantDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingRecordingDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingSummaryDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingChatMessageDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingTranscriptionDO;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
import cn.iocoder.yudao.module.system.framework.livekit.config.LiveKitProperties;
import cn.iocoder.yudao.module.system.service.meeting.MeetingChatService;
import cn.iocoder.yudao.module.system.service.meeting.MeetingService;
import cn.hutool.core.io.IoUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.MEETING_CHAT_FILE_TOO_BIG;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.MEETING_NOT_EXISTS;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.MEETING_NOT_PARTICIPANT;

@Tag(name = "管理后台 - 在线会议")
@RestController
@RequestMapping("/system/meeting")
@Validated
public class MeetingController {

    @Resource
    private MeetingService meetingService;

    @Resource
    private MeetingChatService meetingChatService;

    @Resource
    private LiveKitProperties liveKitProperties;

    @Resource
    private FileApi fileApi;

    @PostMapping("/create")
    @Operation(summary = "创建在线会议")
    public CommonResult<Long> createMeeting(@Valid @RequestBody MeetingCreateReqVO reqVO) {
        Long meetingId = meetingService.createMeeting(reqVO, getLoginUserId());
        return success(meetingId);
    }

    @PutMapping("/update")
    @Operation(summary = "更新在线会议")
    public CommonResult<Boolean> updateMeeting(@Valid @RequestBody MeetingUpdateReqVO reqVO) {
        meetingService.updateMeeting(reqVO, getLoginUserId());
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消在线会议")
    public CommonResult<Boolean> cancelMeeting(@RequestParam("id") Long id) {
        meetingService.cancelMeeting(id, getLoginUserId());
        return success(true);
    }

    @PostMapping("/invite")
    @Operation(summary = "邀请参会人")
    public CommonResult<Boolean> inviteParticipants(@Valid @RequestBody MeetingInviteReqVO reqVO) {
        meetingService.inviteParticipants(reqVO.getMeetingId(), reqVO.getUserIds(), getLoginUserId());
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取会议详情")
    public CommonResult<MeetingRespVO> getMeeting(@RequestParam("id") Long id) {
        SystemMeetingDO meeting = meetingService.getMeeting(id);
        List<SystemMeetingParticipantDO> participants = meetingService.getParticipants(id);
        return success(toMeetingRespVO(meeting, participants));
    }

    @GetMapping("/participants")
    @Operation(summary = "商业级：参与人分页（大会议时使用）")
    public CommonResult<PageResult<MeetingRespVO.ParticipantRespVO>> getParticipantsPage(
            @RequestParam("id") Long meetingId,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "50") Integer pageSize) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        PageResult<SystemMeetingParticipantDO> page = meetingService.getParticipantsPage(meetingId, pageParam);
        List<MeetingRespVO.ParticipantRespVO> list = page.getList().stream().map(p -> {
            MeetingRespVO.ParticipantRespVO vo = new MeetingRespVO.ParticipantRespVO();
            vo.setId(p.getId());
            vo.setUserId(p.getUserId());
            vo.setRole(p.getRole());
            vo.setInviteStatus(p.getInviteStatus());
            vo.setJoinStatus(p.getJoinStatus());
            vo.setLanguagePref(p.getLanguagePref());
            return vo;
        }).collect(Collectors.toList());
        return success(new PageResult<>(list, page.getTotal()));
    }

    @GetMapping("/get-by-room")
    @Operation(summary = "按房间名获取会议（供转写 Agent 解析 meetingId）")
    public CommonResult<MeetingRespVO> getMeetingByRoom(@RequestParam("roomName") String roomName) {
        SystemMeetingDO meeting = meetingService.getMeetingByRoomName(roomName);
        if (meeting == null) {
            throw exception(MEETING_NOT_EXISTS);
        }
        List<SystemMeetingParticipantDO> participants = meetingService.getParticipants(meeting.getId());
        return success(toMeetingRespVO(meeting, participants));
    }

    @GetMapping("/my")
    @Operation(summary = "我的会议列表")
    public CommonResult<List<MeetingRespVO>> getMyMeetings(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "from", required = false) String from,
            @RequestParam(value = "to", required = false) String to) {
        Long userId = getLoginUserId();
        List<SystemMeetingDO> meetings = meetingService.getMyMeetings(userId, status, from, to);
        List<MeetingRespVO> result = meetings.stream().map(m -> {
            List<SystemMeetingParticipantDO> parts = meetingService.getParticipants(m.getId());
            return toMeetingRespVO(m, parts);
        }).collect(Collectors.toList());
        return success(result);
    }

    @GetMapping("/by-conversation")
    @Operation(summary = "按 IM 会话查看会议（数字 ID）")
    public CommonResult<List<MeetingRespVO>> getMeetingsByConversation(
            @RequestParam("conversationId") Long conversationId) {
        List<SystemMeetingDO> meetings = meetingService.getMeetingsByConversation(conversationId);
        List<MeetingRespVO> result = meetings.stream().map(m -> {
            List<SystemMeetingParticipantDO> parts = meetingService.getParticipants(m.getId());
            return toMeetingRespVO(m, parts);
        }).collect(Collectors.toList());
        return success(result);
    }

    @GetMapping("/by-conversation-rid")
    @Operation(summary = "按 IM 会话 RID 查看会议（Rocket.Chat 等字符串 room id）")
    public CommonResult<List<MeetingRespVO>> getMeetingsByConversationRid(
            @RequestParam("conversationRid") String conversationRid) {
        List<SystemMeetingDO> meetings = meetingService.getMeetingsByConversationRid(conversationRid);
        List<MeetingRespVO> result = meetings.stream().map(m -> {
            List<SystemMeetingParticipantDO> parts = meetingService.getParticipants(m.getId());
            return toMeetingRespVO(m, parts);
        }).collect(Collectors.toList());
        return success(result);
    }

    @PostMapping("/token")
    @Operation(summary = "获取入会 token")
    public CommonResult<MeetingTokenRespVO> getMeetingToken(
            @RequestParam("id") Long id,
            @RequestBody(required = false) MeetingTokenReqVO reqVO) {
        String languagePref = reqVO != null ? reqVO.getLanguagePref() : null;
        String token = meetingService.generateMeetingToken(id, getLoginUserId(), languagePref);
        SystemMeetingDO meeting = meetingService.getMeeting(id);

        MeetingTokenRespVO resp = new MeetingTokenRespVO();
        resp.setMeetingId(id);
        resp.setRoomName(meeting.getRoomName());
        resp.setToken(token);
        resp.setServerUrl(liveKitProperties.getServerUrl());
        return success(resp);
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "刷新入会 token（长会议续期，不修改会议/参与者状态）")
    public CommonResult<MeetingTokenRespVO> refreshMeetingToken(
            @RequestParam("id") Long id,
            @RequestBody(required = false) MeetingTokenReqVO reqVO) {
        String token = meetingService.refreshMeetingToken(id, getLoginUserId());
        SystemMeetingDO meeting = meetingService.getMeeting(id);

        MeetingTokenRespVO resp = new MeetingTokenRespVO();
        resp.setMeetingId(id);
        resp.setRoomName(meeting.getRoomName());
        resp.setToken(token);
        resp.setServerUrl(liveKitProperties.getServerUrl());
        return success(resp);
    }

    @PostMapping("/transcription/callback")
    @Operation(summary = "接收转写回调")
    public CommonResult<Boolean> transcriptionCallback(
            @RequestParam("id") Long id,
            @Valid @RequestBody MeetingTranscriptionCallbackReqVO reqVO) {
        meetingService.saveTranscription(id, reqVO.getSpeakerId(), reqVO.getSpeakerName(),
                reqVO.getLanguage(), reqVO.getStartTime(), reqVO.getEndTime(),
                reqVO.getTextOriginal(), reqVO.getTextMainLang(), reqVO.getSegmentIndex(),
                reqVO.getExtra());
        return success(true);
    }

    @GetMapping("/transcriptions")
    @Operation(summary = "获取会议转写")
    public CommonResult<List<MeetingTranscriptionRespVO>> getTranscriptions(
            @RequestParam("id") Long id,
            @RequestParam(value = "language", required = false) String language) {
        List<SystemMeetingTranscriptionDO> list = meetingService.getTranscriptions(id, language);
        List<MeetingTranscriptionRespVO> result = list.stream()
                .map(this::toTranscriptionRespVO)
                .collect(Collectors.toList());
        return success(result);
    }

    @PostMapping("/summary/generate")
    @Operation(summary = "触发纪要生成")
    public CommonResult<Boolean> generateSummary(
            @RequestParam("id") Long id,
            @RequestParam(value = "language", required = false) String language) {
        meetingService.generateSummary(id, language);
        return success(true);
    }

    @GetMapping("/summary")
    @Operation(summary = "获取会议纪要")
    public CommonResult<List<MeetingSummaryRespVO>> getSummary(
            @RequestParam("id") Long id,
            @RequestParam(value = "language", required = false) String language) {
        List<SystemMeetingSummaryDO> list = meetingService.getSummaries(id, language);
        List<MeetingSummaryRespVO> result = list.stream()
                .map(this::toSummaryRespVO)
                .collect(Collectors.toList());
        return success(result);
    }

    @PostMapping("/mute-participant")
    @Operation(summary = "主持人静音指定参会人")
    public CommonResult<Boolean> muteParticipant(@Valid @RequestBody MeetingParticipantActionReqVO reqVO) {
        meetingService.muteParticipant(reqVO.getMeetingId(), reqVO.getParticipantIdentity(), getLoginUserId());
        return success(true);
    }

    @PostMapping("/remove-participant")
    @Operation(summary = "主持人请出指定参会人")
    public CommonResult<Boolean> removeParticipant(@Valid @RequestBody MeetingParticipantActionReqVO reqVO) {
        meetingService.removeParticipant(reqVO.getMeetingId(), reqVO.getParticipantIdentity(), getLoginUserId());
        return success(true);
    }

    @PostMapping("/leave")
    @Operation(summary = "参会人离会")
    public CommonResult<Boolean> leaveMeeting(@RequestParam("id") Long id) {
        meetingService.leaveMeeting(id, getLoginUserId());
        return success(true);
    }

    @PostMapping("/chat/upload")
    @Operation(summary = "上传会议聊天附件")
    public CommonResult<MeetingChatUploadRespVO> uploadChatFile(
            @RequestParam("meetingId") Long meetingId,
            @RequestParam("file") MultipartFile file) throws Exception {
        Long userId = getLoginUserId();
        meetingService.getMeeting(meetingId);
        List<SystemMeetingParticipantDO> participants = meetingService.getParticipants(meetingId);
        boolean isParticipant = participants.stream().anyMatch(p -> userId.equals(p.getUserId()));
        if (!isParticipant) {
            throw exception(MEETING_NOT_PARTICIPANT);
        }
        byte[] content = IoUtil.readBytes(file.getInputStream());
        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
        String mimeType = file.getContentType();
        boolean isImage = mimeType != null && mimeType.startsWith("image/");
        long maxBytes = isImage ? 10L * 1024 * 1024 : 50L * 1024 * 1024;
        if (content.length > maxBytes) {
            throw exception(MEETING_CHAT_FILE_TOO_BIG, isImage ? "图片不超过 10MB" : "文件不超过 50MB");
        }
        String directory = "meeting/" + meetingId + "/chat";
        String url = fileApi.createFile(content, fileName, directory, file.getContentType());

        MeetingChatUploadRespVO vo = new MeetingChatUploadRespVO();
        vo.setUrl(url);
        vo.setName(fileName);
        vo.setSize((long) content.length);
        vo.setMimeType(file.getContentType());
        return success(vo);
    }

    @PostMapping("/chat/send")
    @Operation(summary = "发送会议聊天消息")
    public CommonResult<Long> sendChatMessage(@Valid @RequestBody MeetingChatMessageReqVO reqVO) {
        Long id = meetingChatService.sendMessage(reqVO, getLoginUserId());
        return success(id);
    }

    @GetMapping("/chat/list")
    @Operation(summary = "获取会议聊天消息列表")
    public CommonResult<List<MeetingChatMessageRespVO>> getChatMessages(
            @RequestParam("id") Long meetingId,
            @RequestParam(value = "afterId", required = false) Long afterId,
            @RequestParam(value = "limit", defaultValue = "50") Integer limit) {
        List<SystemMeetingChatMessageDO> list = meetingChatService.getMessages(meetingId, getLoginUserId(), afterId, limit);
        List<MeetingChatMessageRespVO> result = list.stream().map(this::toChatMessageRespVO).collect(Collectors.toList());
        return success(result);
    }

    @PostMapping("/recording/start")
    @Operation(summary = "开始录制（仅主持人）")
    public CommonResult<MeetingRecordingStartRespVO> startRecording(@RequestParam("id") Long id) {
        String egressId = meetingService.startRecording(id, getLoginUserId());
        MeetingRecordingStartRespVO vo = new MeetingRecordingStartRespVO();
        vo.setEgressId(egressId);
        return success(vo);
    }

    @PostMapping("/recording/stop")
    @Operation(summary = "停止录制（仅主持人）")
    public CommonResult<Boolean> stopRecording(
            @RequestParam("id") Long id,
            @Valid @RequestBody MeetingRecordingStopReqVO reqVO) {
        meetingService.stopRecording(id, reqVO.getEgressId(), getLoginUserId());
        return success(true);
    }

    @GetMapping("/recording/status")
    @Operation(summary = "获取录制状态")
    public CommonResult<MeetingRecordingStatusRespVO> getRecordingStatus(@RequestParam("id") Long id) {
        MeetingService.RecordingStatus s = meetingService.getRecordingStatus(id);
        MeetingRecordingStatusRespVO vo = new MeetingRecordingStatusRespVO();
        vo.setEgressId(s.egressId());
        vo.setRunning(s.running());
        vo.setFileUrl(s.fileUrl());
        return success(vo);
    }

    @GetMapping("/recordings")
    @Operation(summary = "获取会议录制列表")
    public CommonResult<List<MeetingRecordingRespVO>> getMeetingRecordings(@RequestParam("id") Long id) {
        List<SystemMeetingRecordingDO> list = meetingService.getMeetingRecordings(id);
        List<MeetingRecordingRespVO> result = list.stream().map(this::toRecordingRespVO).collect(Collectors.toList());
        return success(result);
    }

    // ========== convert helpers ==========

    private MeetingRespVO toMeetingRespVO(SystemMeetingDO meeting, List<SystemMeetingParticipantDO> participants) {
        MeetingRespVO vo = new MeetingRespVO();
        vo.setId(meeting.getId());
        vo.setTitle(meeting.getTitle());
        vo.setDescription(meeting.getDescription());
        vo.setOrganizerId(meeting.getOrganizerId());
        vo.setStartTime(meeting.getStartTime());
        vo.setEndTime(meeting.getEndTime());
        vo.setStatus(meeting.getStatus());
        vo.setRoomName(meeting.getRoomName());
        vo.setImConversationId(meeting.getImConversationId());
        vo.setImConversationRid(meeting.getImConversationRid());
        vo.setIsRecurring(meeting.getIsRecurring());
        vo.setRecurrenceRule(meeting.getRecurrenceRule());
        vo.setExtra(meeting.getExtra());
        vo.setCreateTime(meeting.getCreateTime());
        if (participants != null) {
            vo.setParticipants(participants.stream().map(p -> {
                MeetingRespVO.ParticipantRespVO pvo = new MeetingRespVO.ParticipantRespVO();
                pvo.setId(p.getId());
                pvo.setUserId(p.getUserId());
                pvo.setRole(p.getRole());
                pvo.setInviteStatus(p.getInviteStatus());
                pvo.setJoinStatus(p.getJoinStatus());
                pvo.setLanguagePref(p.getLanguagePref());
                return pvo;
            }).collect(Collectors.toList()));
        }
        return vo;
    }

    private MeetingTranscriptionRespVO toTranscriptionRespVO(SystemMeetingTranscriptionDO t) {
        MeetingTranscriptionRespVO vo = new MeetingTranscriptionRespVO();
        vo.setId(t.getId());
        vo.setMeetingId(t.getMeetingId());
        vo.setSpeakerId(t.getSpeakerId());
        vo.setSpeakerName(t.getSpeakerName());
        vo.setLanguage(t.getLanguage());
        vo.setStartTime(t.getStartTime());
        vo.setEndTime(t.getEndTime());
        vo.setTextOriginal(t.getTextOriginal());
        vo.setTextMainLang(t.getTextMainLang());
        vo.setSegmentIndex(t.getSegmentIndex());
        return vo;
    }

    private MeetingSummaryRespVO toSummaryRespVO(SystemMeetingSummaryDO s) {
        MeetingSummaryRespVO vo = new MeetingSummaryRespVO();
        vo.setId(s.getId());
        vo.setMeetingId(s.getMeetingId());
        vo.setLanguage(s.getLanguage());
        vo.setSummary(s.getSummary());
        vo.setDecisions(s.getDecisions());
        vo.setActionItems(s.getActionItems());
        vo.setGeneratedBy(s.getGeneratedBy());
        vo.setGeneratedAt(s.getGeneratedAt());
        return vo;
    }

    private MeetingRecordingRespVO toRecordingRespVO(SystemMeetingRecordingDO r) {
        MeetingRecordingRespVO vo = new MeetingRecordingRespVO();
        vo.setId(r.getId());
        vo.setMeetingId(r.getMeetingId());
        vo.setEgressId(r.getEgressId());
        vo.setFileUrl(r.getFileUrl());
        vo.setStatus(r.getStatus());
        vo.setCreateTime(r.getCreateTime());
        return vo;
    }

    private MeetingChatMessageRespVO toChatMessageRespVO(SystemMeetingChatMessageDO m) {
        MeetingChatMessageRespVO vo = new MeetingChatMessageRespVO();
        vo.setId(m.getId());
        vo.setMeetingId(m.getMeetingId());
        vo.setSenderId(m.getSenderId());
        vo.setSenderName(m.getSenderName());
        vo.setTargetUserId(m.getTargetUserId());
        vo.setContent(m.getContent());
        vo.setMsgType(m.getMsgType());
        vo.setCreateTime(m.getCreateTime());
        vo.setIsPrivate(m.getTargetUserId() != null);
        vo.setAttachmentUrl(m.getAttachmentUrl());
        vo.setAttachmentName(m.getAttachmentName());
        vo.setAttachmentSize(m.getAttachmentSize());
        vo.setAttachmentMime(m.getAttachmentMime());
        return vo;
    }
}
