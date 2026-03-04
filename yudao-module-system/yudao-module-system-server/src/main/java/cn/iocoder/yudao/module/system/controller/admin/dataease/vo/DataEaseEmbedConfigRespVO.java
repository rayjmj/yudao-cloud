package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - DataEase 嵌入配置响应 VO（不含 app_secret）")
@Data
public class DataEaseEmbedConfigRespVO {

    @Schema(description = "嵌入式应用 APP ID")
    private String appId;
    @Schema(description = "嵌入入口路径")
    private String chartViewPath;
    @Schema(description = "是否已配置 APP Secret（不返回实际值）")
    private Boolean appSecretConfigured;
}
