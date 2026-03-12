package cn.iocoder.yudao.module.system.controller.admin.im.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 请求：发起 1v1 通话
 *
 * @author yudao
 */
@Schema(description = "管理后台 - 发起 IM 通话 Request VO")
@Data
public class ImCallStartReqVO {

    @Schema(description = "IM 会话ID（如 Rocket.Chat rid）", requiredMode = Schema.RequiredMode.REQUIRED, example = "GENERAL")
    @NotBlank(message = "conversationId 不能为空")
    @Size(max = 128, message = "会话ID长度不能超过 128")
    private String conversationId;

    @Schema(description = "目标用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "targetUserId 不能为空")
    private Long targetUserId;

    @Schema(description = "通话模式：audio/video", example = "audio")
    @Pattern(regexp = "^(audio|video)?$", message = "通话模式只能为 audio 或 video")
    private String mode;
}

