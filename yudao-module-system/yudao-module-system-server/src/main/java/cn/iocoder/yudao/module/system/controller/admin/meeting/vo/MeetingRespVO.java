package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 在线会议详情 Response VO")
@Data
public class MeetingRespVO {

    private Long id;
    private String title;
    private String description;
    private Long organizerId;
    private String organizerName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String roomName;
    private Long imConversationId;
    private String imConversationRid;
    private Boolean isRecurring;
    private String recurrenceRule;
    private String extra;
    private LocalDateTime createTime;
    private List<ParticipantRespVO> participants;

    @Data
    public static class ParticipantRespVO {
        private Long id;
        private Long userId;
        private String userName;
        private String avatar;
        private String role;
        private String inviteStatus;
        private String joinStatus;
        private String languagePref;
    }
}
