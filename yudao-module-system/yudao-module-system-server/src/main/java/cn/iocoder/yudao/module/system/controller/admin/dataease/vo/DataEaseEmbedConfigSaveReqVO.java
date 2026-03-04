package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Schema(description = "管理后台 - DataEase 嵌入配置保存请求 VO")
@Data
public class DataEaseEmbedConfigSaveReqVO {

    @Schema(description = "嵌入式应用 APP ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "app-xxx")
    @NotBlank(message = "APP ID 不能为空")
    private String appId;

    @Schema(description = "嵌入式应用 APP Secret（为空则不更新，保留原值）")
    private String appSecret;

    @Schema(description = "嵌入入口路径", example = "/#/chart-view")
    private String chartViewPath;
}
