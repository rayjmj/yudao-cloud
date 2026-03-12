package cn.iocoder.yudao.module.system.controller.admin.im.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - 发起群通话 Request VO")
@Data
public class GroupCallStartReqVO {

    @Schema(description = "群聊会话ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "conversationId 不能为空")
    @Size(max = 128)
    private String conversationId;

    @Schema(description = "通话模式：audio/video", example = "audio")
    @Pattern(regexp = "^(audio|video)?$", message = "通话模式只能为 audio 或 video")
    private String mode;
}
