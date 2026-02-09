package cn.iocoder.yudao.module.bpm.controller.admin.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 汇报评论创建 Request VO")
@Data
public class BpmReportCommentCreateReqVO {

    @Schema(description = "汇报 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "汇报 ID 不能为空")
    private Long reportId;

    @Schema(description = "评论内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "做得不错")
    @NotEmpty(message = "评论内容不能为空")
    private String content;

    @Schema(description = "父评论 ID（0=顶级评论）", example = "0")
    private Long parentId;

}
