package cn.iocoder.yudao.module.bpm.controller.admin.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 汇报评论 Response VO")
@Data
public class BpmReportCommentRespVO {

    @Schema(description = "评论编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "汇报 ID")
    private Long reportId;

    @Schema(description = "评论人 ID")
    private Long userId;

    @Schema(description = "评论人姓名")
    private String userNickname;

    @Schema(description = "评论人头像")
    private String userAvatar;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "父评论 ID")
    private Long parentId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "子评论列表")
    private List<BpmReportCommentRespVO> children;

}
