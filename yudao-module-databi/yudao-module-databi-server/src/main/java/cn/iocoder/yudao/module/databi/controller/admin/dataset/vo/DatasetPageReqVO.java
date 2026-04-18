package cn.iocoder.yudao.module.databi.controller.admin.dataset.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 数据集分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DatasetPageReqVO extends PageParam {

    @Schema(description = "数据集名称，模糊匹配", example = "销售数据集")
    private String name;

    @Schema(description = "数据集类型", example = "1")
    private Integer type;

    @Schema(description = "数据源编号", example = "1024")
    private Long datasourceId;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
