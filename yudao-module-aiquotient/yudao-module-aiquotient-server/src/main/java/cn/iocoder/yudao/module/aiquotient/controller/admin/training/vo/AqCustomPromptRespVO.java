package cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 智能问数自定义提示词 Response VO")
@Data
public class AqCustomPromptRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long datasourceId;

    @Schema(description = "提示词名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "SQL优化提示")
    private String name;

    @Schema(description = "提示词内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "请生成优化的SQL查询")
    private String content;

    @Schema(description = "类型: 0=SQL生成 1=数据分析 2=数据预测", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer type;

    @Schema(description = "状态: 0=启用 1=禁用", example = "0")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
