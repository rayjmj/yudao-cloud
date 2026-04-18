package cn.iocoder.yudao.module.databi.controller.admin.plugin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

@Schema(description = "管理后台 - 插件创建 Request VO")
@Data
public class PluginSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "插件名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "地图组件")
    @NotBlank(message = "插件名称不能为空")
    private String name;

    @Schema(description = "插件类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "chart")
    @NotBlank(message = "插件类型不能为空")
    private String type;

    @Schema(description = "类名", example = "cn.iocoder.yudao.module.databi.plugin.MapChart")
    private String className;

    @Schema(description = "版本号", example = "1.0.0")
    private String version;

    @Schema(description = "配置")
    private Map<String, Object> config;

    @Schema(description = "Jar包URL", example = "https://example.com/plugin.jar")
    private String jarUrl;

}
