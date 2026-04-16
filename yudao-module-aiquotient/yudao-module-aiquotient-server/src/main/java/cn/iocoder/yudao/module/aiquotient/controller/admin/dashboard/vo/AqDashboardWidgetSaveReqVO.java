package cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数仪表板组件新增/修改 Request VO")
@Data
public class AqDashboardWidgetSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "仪表板编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "仪表板编号不能为空")
    private Long dashboardId;

    @Schema(description = "问答记录编号", example = "100")
    private Long recordId;

    @Schema(description = "组件类型", example = "chart")
    private String type;

    @Schema(description = "组件标题", example = "月销售额趋势")
    private String title;

    @Schema(description = "组件配置(JSON)")
    private String config;

    @Schema(description = "X坐标", example = "0")
    private Integer positionX;

    @Schema(description = "Y坐标", example = "0")
    private Integer positionY;

    @Schema(description = "宽度(栅格数)", example = "6")
    private Integer width;

    @Schema(description = "高度(栅格数)", example = "4")
    private Integer height;

    @Schema(description = "排序", example = "0")
    private Integer sort;

}
