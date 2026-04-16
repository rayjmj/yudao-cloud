package cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数提问 Request VO")
@Data
public class AqQuestionReqVO {

    @Schema(description = "会话编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "会话编号不能为空")
    private Long chatId;

    @Schema(description = "用户问题", requiredMode = Schema.RequiredMode.REQUIRED, example = "今年的订单总量是多少？")
    @NotEmpty(message = "问题不能为空")
    private String question;

    @Schema(description = "数据源编号（覆盖会话默认）", example = "1")
    private Long datasourceId;

    @Schema(description = "AI 模型编号（覆盖会话默认）", example = "1")
    private Long modelId;

}
