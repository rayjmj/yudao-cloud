package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Schema(description = "管理后台 - Rocket.Chat 代理请求 VO")
@Data
public class RocketChatProxyReqVO {

    @Schema(description = "RC API 路径（如 /subscriptions.get）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "path 不能为空")
    private String path;
    @Schema(description = "请求方法", requiredMode = Schema.RequiredMode.REQUIRED, example = "GET")
    @NotBlank(message = "method 不能为空")
    private String method;
    @Schema(description = "查询参数（GET）或 Body（POST）")
    private Map<String, Object> params;
}
