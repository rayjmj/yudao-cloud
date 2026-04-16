package cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数自定义提示词新增/修改 Request VO")
@Data
public class AqCustomPromptSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "数据源编号不能为空")
    private Long datasourceId;

    @Schema(description = "提示词名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "SQL优化提示")
    @NotEmpty(message = "提示词名称不能为空")
    private String name;

    @Schema(description = "提示词内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "请生成优化的SQL查询")
    @NotEmpty(message = "提示词内容不能为空")
    private String content;

    @Schema(description = "类型: 0=SQL生成 1=数据分析 2=数据预测", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "类型不能为空")
    private Integer type;

    @Schema(description = "状态: 0=启用 1=禁用", example = "0")
    private Integer status;

}
