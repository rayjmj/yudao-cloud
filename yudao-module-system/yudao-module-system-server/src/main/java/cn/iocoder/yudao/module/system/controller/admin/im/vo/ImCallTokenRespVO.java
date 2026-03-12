package cn.iocoder.yudao.module.system.controller.admin.im.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 响应：IM 通话 LiveKit Token
 *
 * @author yudao
 */
@Schema(description = "管理后台 - IM 通话 LiveKit Token Response VO")
@Data
public class ImCallTokenRespVO {

    @Schema(description = "通话ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long callId;

    @Schema(description = "LiveKit 访问 Token（JWT）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String token;

    @Schema(description = "LiveKit Server 信令地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String serverUrl;

    @Schema(description = "LiveKit 房间名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roomName;

    @Schema(description = "通话模式：audio/video", requiredMode = Schema.RequiredMode.REQUIRED)
    private String mode;
}

