package cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数会话创建 Request VO")
@Data
public class AqChatCreateReqVO {

    @Schema(description = "数据源编号", example = "1")
    private Long datasourceId;

    @Schema(description = "AI 模型编号", example = "1")
    private Long modelId;

    @Schema(description = "会话标题", example = "订单分析")
    private String title;

}
