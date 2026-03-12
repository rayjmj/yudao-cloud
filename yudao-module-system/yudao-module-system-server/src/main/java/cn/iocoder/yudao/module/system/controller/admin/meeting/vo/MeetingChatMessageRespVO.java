package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 会议聊天消息 Response VO")
@Data
public class MeetingChatMessageRespVO {

    private Long id;
    private Long meetingId;
    private Long senderId;
    private String senderName;
    private Long targetUserId;
    private String content;
    private String msgType;
    private LocalDateTime createTime;

    @Schema(description = "是否私聊消息（仅收件人可见）")
    private Boolean isPrivate;
}
