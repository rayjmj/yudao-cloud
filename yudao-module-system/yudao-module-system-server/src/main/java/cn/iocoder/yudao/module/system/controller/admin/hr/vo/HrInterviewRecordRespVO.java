package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 面试记录 Response VO")
@Data
public class HrInterviewRecordRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "简历ID")
    private Long resumeId;

    @Schema(description = "面试轮次")
    private Integer round;

    @Schema(description = "轮次名称")
    private String roundName;

    @Schema(description = "面试官用户ID")
    private Long interviewerUserId;

    @Schema(description = "面试官姓名")
    private String interviewerName;

    @Schema(description = "面试时间")
    private LocalDateTime interviewTime;

    @Schema(description = "时长（分钟）")
    private Integer duration;

    @Schema(description = "结果")
    private Integer result;

    @Schema(description = "面试评价")
    private String evaluation;

    @Schema(description = "综合评分")
    private Integer score;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
