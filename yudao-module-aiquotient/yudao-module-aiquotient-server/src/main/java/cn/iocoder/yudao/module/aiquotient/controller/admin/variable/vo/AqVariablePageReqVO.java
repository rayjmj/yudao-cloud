package cn.iocoder.yudao.module.aiquotient.controller.admin.variable.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数变量分页 Request VO")
@Data
public class AqVariablePageReqVO extends PageParam {

    @Schema(description = "数据源编号", example = "10")
    private Long datasourceId;

    @Schema(description = "变量名称", example = "current_date")
    private String name;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
