package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 会议聊天发送 Request VO")
@Data
public class MeetingChatMessageReqVO {

    @Schema(description = "会议ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "会议ID不能为空")
    private Long meetingId;

    @Schema(description = "消息内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "大家好")
    @NotBlank(message = "消息内容不能为空")
    private String content;

    @Schema(description = "消息类型：TEXT/EMOJI/IMAGE", example = "TEXT")
    private String msgType;

    @Schema(description = "私聊目标用户ID，不传或null表示群发所有人", example = "2")
    private Long targetUserId;
}
