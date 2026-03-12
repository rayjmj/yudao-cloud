package cn.iocoder.yudao.module.system.controller.admin.livekit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 请求：生成 LiveKit 访问 Token
 *
 * <p>该接口主要用于管理后台 / 内部服务调试以及前期接入，后续可根据业务拆分为会议/通话专用接口。</p>
 *
 * @author yudao
 */
@Schema(description = "管理后台 - 生成 LiveKit 访问 Token Request VO")
@Data
public class LiveKitTokenCreateReqVO {

    @Schema(description = "房间名", requiredMode = Schema.RequiredMode.REQUIRED, example = "demo-room")
    @NotBlank(message = "房间名不能为空")
    @Size(max = 128, message = "房间名长度不能超过 128")
    private String roomName;

    @Schema(description = "参会人身份标识（建议使用 userId 或 userType:tenant:userId 组合）",
            required = true, example = "admin:1:1001")
    @NotBlank(message = "身份标识不能为空")
    @Size(max = 128, message = "身份标识长度不能超过 128")
    private String identity;

    @Schema(description = "Token 有效期（秒），默认 3600，最小 60，最大 86400", example = "3600")
    @Min(value = 60, message = "有效期最小 60 秒")
    @Max(value = 86400, message = "有效期最大 86400 秒")
    private Long ttlSeconds = 3600L;

    @Schema(description = "是否允许发布音视频轨道", example = "true")
    private Boolean canPublish = true;

    @Schema(description = "是否允许订阅他人轨道", example = "true")
    private Boolean canSubscribe = true;

    @Schema(description = "是否允许发送数据通道消息", example = "true")
    private Boolean canPublishData = true;
}

