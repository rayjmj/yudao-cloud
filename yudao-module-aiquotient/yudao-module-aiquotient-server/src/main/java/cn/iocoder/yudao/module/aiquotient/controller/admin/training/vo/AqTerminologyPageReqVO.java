package cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数业务术语分页 Request VO")
@Data
public class AqTerminologyPageReqVO extends PageParam {

    @Schema(description = "数据源编号", example = "1")
    private Long datasourceId;

    @Schema(description = "术语名称", example = "GMV")
    private String term;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
