package cn.iocoder.yudao.module.databi.controller.admin.chart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 图表创建/修改 Request VO")
@Data
public class ChartSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "图表名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "销售趋势图")
    @NotBlank(message = "图表名称不能为空")
    private String name;

    @Schema(description = "图表类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "bar")
    @NotBlank(message = "图表类型不能为空")
    private String chartType;

    @Schema(description = "数据集编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "数据集编号不能为空")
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

    @Schema(description = "参考线配置")
    private List<Map<String, Object>> referenceLines;

    @Schema(description = "条件样式")
    private List<Map<String, Object>> conditionalStyles;

    @Schema(description = "空值处理方式", example = "ZERO")
    private String nullHandling;

    @Schema(description = "自动刷新间隔(秒)", example = "0")
    private Integer refreshInterval;

    @Schema(description = "下钻字段配置")
    private List<Map<String, Object>> drillFields;

    @Schema(description = "联动配置")
    private Map<String, Object> linkageConfig;

    @Schema(description = "结果行数限制", example = "1000")
    private Integer resultLimit;

    @Schema(description = "文件夹编号", example = "1")
    private Long folderId;

}
