package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 会议聊天发送 Request VO")
@Data
public class MeetingChatMessageReqVO {

    @Schema(description = "会议ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "会议ID不能为空")
    private Long meetingId;

    @Schema(description = "消息内容，图片/文件时可作说明，可为空", example = "大家好")
    private String content;

    @Schema(description = "消息类型：TEXT/EMOJI/IMAGE/FILE", example = "TEXT")
    private String msgType;

    @Schema(description = "私聊目标用户ID，不传或null表示群发所有人", example = "2")
    private Long targetUserId;

    @Schema(description = "附件访问 URL（msgType 为 IMAGE/FILE 时必填）")
    private String attachmentUrl;

    @Schema(description = "附件原名")
    private String attachmentName;

    @Schema(description = "附件大小 bytes")
    private Long attachmentSize;

    @Schema(description = "MIME 类型")
    private String attachmentMime;
}
