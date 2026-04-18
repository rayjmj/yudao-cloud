package cn.iocoder.yudao.module.databi.controller.admin.chart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 图表 Response VO")
@Data
public class ChartRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "图表名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "销售趋势图")
    private String name;

    @Schema(description = "图表类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "bar")
    private String chartType;

    @Schema(description = "数据集编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long datasetId;

    @Schema(description = "维度配置")
    private List<Map<String, Object>> dimensions;

    @Schema(description = "度量配置")
    private List<Map<String, Object>> metrics;

    @Schema(description = "过滤条件")
    private List<Map<String, Object>> filters;

    @Schema(description = "排序配置")
    private List<Map<String, Object>> sorts;

    @Schema(description = "样式配置")
    private Map<String, Object> styleConfig;

    @Schema(description = "自定义图表选项")
    private Map<String, Object> customOption;

    @Schema(description = "空值处理方式", example = "ZERO")
    private String nullHandling;

    @Schema(description = "自动刷新间隔(秒)", example = "0")
    private Integer refreshInterval;

    @Schema(description = "结果行数限制", example = "1000")
    private Integer resultLimit;

    @Schema(description = "文件夹编号", example = "1")
    private Long folderId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
