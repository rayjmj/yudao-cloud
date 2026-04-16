package cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 智能问数会话 Response VO")
@Data
public class AqChatRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "数据源编号")
    private Long datasourceId;

    @Schema(description = "AI 模型编号")
    private Long modelId;

    @Schema(description = "会话标题")
    private String title;

    @Schema(description = "标题是否AI生成")
    private Boolean titleGenerated;

    @Schema(description = "来源")
    private Integer origin;

    @Schema(description = "是否置顶")
    private Boolean pinned;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
