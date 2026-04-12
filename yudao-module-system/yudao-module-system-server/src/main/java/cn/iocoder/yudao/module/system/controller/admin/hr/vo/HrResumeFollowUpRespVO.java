package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 简历跟进记录 Response VO")
@Data
public class HrResumeFollowUpRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "简历ID")
    private Long resumeId;

    @Schema(description = "类型: 0备注 1状态变更 2面试记录 3标签变更")
    private Integer type;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "旧状态")
    private Integer oldStatus;

    @Schema(description = "新状态")
    private Integer newStatus;

    @Schema(description = "创建者")
    private String creator;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
