package cn.iocoder.yudao.module.databi.controller.admin.plugin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - 插件 Response VO")
@Data
public class PluginRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "插件名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "地图组件")
    private String name;

    @Schema(description = "插件类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "chart")
    private String type;

    @Schema(description = "类名", example = "cn.iocoder.yudao.module.databi.plugin.MapChart")
    private String className;

    @Schema(description = "版本号", example = "1.0.0")
    private String version;

    @Schema(description = "配置")
    private Map<String, Object> config;

    @Schema(description = "Jar包URL", example = "https://example.com/plugin.jar")
    private String jarUrl;

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
