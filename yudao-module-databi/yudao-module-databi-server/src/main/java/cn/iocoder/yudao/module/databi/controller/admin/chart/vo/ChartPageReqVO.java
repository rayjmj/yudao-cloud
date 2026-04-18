package cn.iocoder.yudao.module.databi.controller.admin.chart.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 图表分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ChartPageReqVO extends PageParam {

    @Schema(description = "图表名称，模糊匹配", example = "销售趋势图")
    private String name;

    @Schema(description = "图表类型", example = "bar")
    private String chartType;

    @Schema(description = "数据集编号", example = "1024")
    private Long datasetId;

}
