package cn.iocoder.yudao.module.system.controller.admin.im.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 响应：待接来电（WebSocket 断开时轮询降级用）
 *
 * @author yudao
 */
@Schema(description = "管理后台 - IM 待接来电 Response VO")
@Data
public class ImCallPendingRespVO {

    @Schema(description = "通话ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long callId;

    @Schema(description = "LiveKit 房间名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roomName;

    @Schema(description = "通话模式：audio/video", requiredMode = Schema.RequiredMode.REQUIRED)
    private String mode;

    @Schema(description = "主叫用户名")
    private String callerName;

    @Schema(description = "主叫用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long callerId;

    @Schema(description = "IM 会话ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String conversationId;
}
