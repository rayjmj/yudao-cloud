package cn.iocoder.yudao.module.databi.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 仪表盘 Response VO")
@Data
public class DashboardRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "仪表盘名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "销售概览")
    private String name;

    @Schema(description = "发布状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "draft")
    private String status;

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

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
