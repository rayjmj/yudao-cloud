package cn.iocoder.yudao.module.system.service.meeting;

import cn.iocoder.yudao.module.system.controller.admin.meeting.vo.MeetingCreateReqVO;
import cn.iocoder.yudao.module.system.controller.admin.meeting.vo.MeetingUpdateReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingDO;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingParticipantDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingRecordingDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingSummaryDO;
import cn.iocoder.yudao.module.system.dal.dataobject.meeting.SystemMeetingTranscriptionDO;

import java.util.List;

public interface MeetingService {

    Long createMeeting(MeetingCreateReqVO reqVO, Long organizerId);

    void updateMeeting(MeetingUpdateReqVO reqVO, Long userId);

    void cancelMeeting(Long meetingId, Long userId);

    SystemMeetingDO getMeeting(Long meetingId);

    /**
     * 按 LiveKit 房间名获取会议（供转写 Agent 解析 meetingId）
     *
     * @param roomName 房间名（如 meet-xxx）
     * @return 会议，若不存在或非会议房间则返回 null
     */
    SystemMeetingDO getMeetingByRoomName(String roomName);

    List<SystemMeetingDO> getMyMeetings(Long userId, String status, String from, String to);

    List<SystemMeetingDO> getMeetingsByConversation(Long conversationId);

    /**
     * 按 IM 会话 RID 查询会议（Rocket.Chat 等字符串 room id）
     */
    List<SystemMeetingDO> getMeetingsByConversationRid(String conversationRid);

    String generateMeetingToken(Long meetingId, Long userId, String languagePref);

    /**
     * 刷新会议 Token（已在会议中的参与者续期 Token，不修改会议/参与者状态）
     *
     * @param meetingId 会议ID
     * @param userId    当前用户ID
     * @return 新的 LiveKit JWT Token
     */
    String refreshMeetingToken(Long meetingId, Long userId);

    void saveTranscription(Long meetingId, Long speakerId, String speakerName, String language,
                           java.time.LocalDateTime startTime, java.time.LocalDateTime endTime,
                           String textOriginal, String textMainLang, Integer segmentIndex, String extra);

    List<SystemMeetingTranscriptionDO> getTranscriptions(Long meetingId, String language);

    void generateSummary(Long meetingId, String language);

    List<SystemMeetingSummaryDO> getSummaries(Long meetingId, String language);

    List<SystemMeetingParticipantDO> getParticipants(Long meetingId);

    /**
     * 商业级：参与人分页（大会议时使用）
     *
     * @param meetingId 会议ID
     * @param pageParam 分页参数
     * @return 分页结果
     */
    PageResult<SystemMeetingParticipantDO> getParticipantsPage(Long meetingId, PageParam pageParam);

    void muteParticipant(Long meetingId, String participantIdentity, Long operatorUserId);

    void removeParticipant(Long meetingId, String participantIdentity, Long operatorUserId);

    /**
     * 参会人离会
     *
     * @param meetingId 会议ID
     * @param userId    当前用户ID
     */
    void leaveMeeting(Long meetingId, Long userId);

    /**
     * 会议中邀请参会人（仅组织者可邀请）
     *
     * @param meetingId      会议 ID
     * @param userIds        被邀请用户 ID 列表
     * @param operatorUserId 操作人（需为组织者）
     */
    void inviteParticipants(Long meetingId, List<Long> userIds, Long operatorUserId);

    /**
     * 开始录制（仅主持人）
     *
     * @param meetingId 会议ID
     * @param userId   当前用户ID
     * @return egressId
     */
    String startRecording(Long meetingId, Long userId);

    /**
     * 停止录制（仅主持人）
     *
     * @param meetingId 会议ID
     * @param egressId  Egress 任务ID
     * @param userId    当前用户ID
     */
    void stopRecording(Long meetingId, String egressId, Long userId);

    /**
     * 获取当前录制状态
     *
     * @param meetingId 会议ID
     * @return 状态信息
     */
    RecordingStatus getRecordingStatus(Long meetingId);

    /**
     * 获取会议录制列表
     *
     * @param meetingId 会议ID
     * @return 录制记录列表
     */
    List<SystemMeetingRecordingDO> getMeetingRecordings(Long meetingId);

    record RecordingStatus(String egressId, boolean running, String fileUrl) {}
}
