package cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数训练样例分页 Request VO")
@Data
public class AqTrainingPageReqVO extends PageParam {

    @Schema(description = "数据源编号", example = "1")
    private Long datasourceId;

    @Schema(description = "问题", example = "查询销售额")
    private String question;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
