package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - DataEase 嵌入 Token 响应 VO")
@Data
public class DataEaseEmbedTokenRespVO {

    @Schema(description = "嵌入式 Token（JWT，供 iframe postMessage 初始化用）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String embeddedToken;

    @Schema(description = "嵌入入口 URL（如 https://dataease.example.com/#/chart-view）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String embedUrl;
}
