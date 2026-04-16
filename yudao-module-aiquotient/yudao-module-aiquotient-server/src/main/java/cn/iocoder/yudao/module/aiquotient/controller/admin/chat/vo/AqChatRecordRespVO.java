package cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 智能问数问答记录 Response VO")
@Data
public class AqChatRecordRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "会话编号")
    private Long chatId;

    @Schema(description = "用户问题")
    private String question;

    @Schema(description = "LLM 原始 SQL 回复")
    private String sqlAnswer;

    @Schema(description = "提取后的 SQL")
    private String sqlText;

    @Schema(description = "执行结果 JSON")
    private String sqlData;

    @Schema(description = "图表配置 JSON")
    private String chartConfig;

    @Schema(description = "数据分析文本")
    private String analysis;

    @Schema(description = "数据预测文本")
    private String predict;

    @Schema(description = "预测数据 JSON")
    private String predictData;

    @Schema(description = "推荐问题 JSON 数组")
    private String recommendedQuestions;

    @Schema(description = "推理思考过程")
    private String reasoningContent;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "是否完成")
    private Boolean finished;

    @Schema(description = "数据源编号")
    private Long datasourceId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
