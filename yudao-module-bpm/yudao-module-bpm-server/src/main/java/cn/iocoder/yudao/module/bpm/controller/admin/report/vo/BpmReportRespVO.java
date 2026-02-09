package cn.iocoder.yudao.module.bpm.controller.admin.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 汇报记录 Response VO")
@Data
public class BpmReportRespVO {

    @Schema(description = "汇报编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "模板 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long templateId;

    @Schema(description = "模板名称", example = "日报")
    private String templateName;

    @Schema(description = "模板类型", example = "1")
    private Integer templateType;

    @Schema(description = "提交人 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "提交人姓名")
    private String userNickname;

    @Schema(description = "提交人头像")
    private String userAvatar;

    @Schema(description = "提交人部门名称")
    private String deptName;

    @Schema(description = "汇报标题")
    private String title;

    @Schema(description = "汇报内容")
    private Map<String, Object> content;

    @Schema(description = "汇报日期")
    private LocalDate reportDate;

    @Schema(description = "状态：0=草稿 1=已提交")
    private Integer status;

    @Schema(description = "已读人数")
    private Integer readCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "接收人列表（详情时返回）")
    private List<ReceiverVO> receivers;

    @Data
    public static class ReceiverVO {
        @Schema(description = "接收人 ID")
        private Long userId;
        @Schema(description = "接收人姓名")
        private String userNickname;
        @Schema(description = "接收人头像")
        private String userAvatar;
        @Schema(description = "阅读状态：0=未读 1=已读")
        private Integer readStatus;
        @Schema(description = "阅读时间")
        private LocalDateTime readTime;
    }

}
