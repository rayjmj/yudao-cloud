package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 面试记录新增/修改 Request VO")
@Data
public class HrInterviewRecordSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "简历ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "简历ID不能为空")
    private Long resumeId;

    @Schema(description = "面试轮次")
    private Integer round;

    @Schema(description = "轮次名称")
    private String roundName;

    @Schema(description = "面试官用户ID")
    private Long interviewerUserId;

    @Schema(description = "面试时间")
    private LocalDateTime interviewTime;

    @Schema(description = "时长（分钟）")
    private Integer duration;

    @Schema(description = "结果: 0待反馈 1通过 2未通过 3待定")
    private Integer result;

    @Schema(description = "面试评价")
    private String evaluation;

    @Schema(description = "综合评分（1-5）")
    private Integer score;

}
