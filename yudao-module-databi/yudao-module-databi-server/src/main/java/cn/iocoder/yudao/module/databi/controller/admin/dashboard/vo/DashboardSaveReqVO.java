package cn.iocoder.yudao.module.databi.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 仪表盘创建/修改 Request VO")
@Data
public class DashboardSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "仪表盘名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "销售概览")
    @NotBlank(message = "仪表盘名称不能为空")
    private String name;

    @Schema(description = "布局配置")
    private Map<String, Object> layoutConfig;

    @Schema(description = "全局样式配置")
    private Map<String, Object> globalStyle;

    @Schema(description = "是否启用水印", example = "false")
    private Boolean watermarkEnabled;

    @Schema(description = "水印内容", example = "机密")
    private String watermarkContent;

    @Schema(description = "外部参数")
    private List<Map<String, Object>> externalParams;

    @Schema(description = "文件夹编号", example = "1")
    private Long folderId;

    @Schema(description = "封面图URL", example = "https://example.com/cover.png")
    private String coverUrl;

}
