package cn.iocoder.yudao.module.databi.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Schema(description = "管理后台 - 仪表盘组件保存 Request VO")
@Data
public class DashboardWidgetSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "仪表盘编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "仪表盘编号不能为空")
    private Long dashboardId;

    @Schema(description = "组件类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "chart")
    private String widgetType;

    @Schema(description = "图表编号", example = "2048")
    private Long chartId;

    @Schema(description = "标题", example = "销售趋势")
    private String title;

    @Schema(description = "栅格X坐标", example = "0")
    private Integer gridX;

    @Schema(description = "栅格Y坐标", example = "0")
    private Integer gridY;

    @Schema(description = "栅格宽度", example = "6")
    private Integer gridW;

    @Schema(description = "栅格高度", example = "4")
    private Integer gridH;

    @Schema(description = "组件配置")
    private Map<String, Object> config;

    @Schema(description = "样式配置")
    private Map<String, Object> styleConfig;

    @Schema(description = "排序序号", example = "0")
    private Integer ordinal;

}
