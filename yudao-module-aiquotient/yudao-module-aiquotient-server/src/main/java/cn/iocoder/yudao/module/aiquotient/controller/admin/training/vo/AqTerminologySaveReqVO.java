package cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数业务术语新增/修改 Request VO")
@Data
public class AqTerminologySaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "数据源编号不能为空")
    private Long datasourceId;

    @Schema(description = "术语名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "GMV")
    @NotEmpty(message = "术语名称不能为空")
    private String term;

    @Schema(description = "术语解释", requiredMode = Schema.RequiredMode.REQUIRED, example = "GMV即商品交易总额")
    @NotEmpty(message = "术语解释不能为空")
    private String explanation;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
