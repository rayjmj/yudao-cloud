package cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数训练样例新增/修改 Request VO")
@Data
public class AqTrainingSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "数据源编号不能为空")
    private Long datasourceId;

    @Schema(description = "问题", requiredMode = Schema.RequiredMode.REQUIRED, example = "查询销售额Top10")
    @NotEmpty(message = "问题不能为空")
    private String question;

    @Schema(description = "SQL文本", requiredMode = Schema.RequiredMode.REQUIRED, example = "SELECT * FROM orders LIMIT 10")
    @NotEmpty(message = "SQL文本不能为空")
    private String sqlText;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
