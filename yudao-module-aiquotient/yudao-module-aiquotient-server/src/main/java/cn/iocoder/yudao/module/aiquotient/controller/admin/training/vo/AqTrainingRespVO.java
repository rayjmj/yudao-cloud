package cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 智能问数训练样例 Response VO")
@Data
public class AqTrainingRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long datasourceId;

    @Schema(description = "问题", requiredMode = Schema.RequiredMode.REQUIRED, example = "查询销售额Top10")
    private String question;

    @Schema(description = "SQL文本", requiredMode = Schema.RequiredMode.REQUIRED, example = "SELECT * FROM orders LIMIT 10")
    private String sqlText;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
