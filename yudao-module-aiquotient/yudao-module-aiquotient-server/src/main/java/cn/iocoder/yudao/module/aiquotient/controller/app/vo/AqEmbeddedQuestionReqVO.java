package cn.iocoder.yudao.module.aiquotient.controller.app.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "嵌入式助手 - 提问 Request VO")
@Data
public class AqEmbeddedQuestionReqVO {

    @Schema(description = "用户问题", requiredMode = Schema.RequiredMode.REQUIRED, example = "今年的订单总量是多少？")
    @NotEmpty(message = "问题不能为空")
    private String question;

    @Schema(description = "会话编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long chatId;

}
