package cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 智能问数业务术语 Response VO")
@Data
public class AqTerminologyRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long datasourceId;

    @Schema(description = "术语名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "GMV")
    private String term;

    @Schema(description = "术语解释", requiredMode = Schema.RequiredMode.REQUIRED, example = "GMV即商品交易总额")
    private String explanation;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
