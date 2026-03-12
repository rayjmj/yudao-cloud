package cn.iocoder.yudao.module.system.controller.admin.livekit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 响应：LiveKit 访问 Token
 *
 * @author yudao
 */
@Schema(description = "管理后台 - LiveKit 访问 Token Response VO")
@Data
public class LiveKitTokenRespVO {

    @Schema(description = "访问 Token（JWT）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String token;

    @Schema(description = "LiveKit Server 信令地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String serverUrl;
}

