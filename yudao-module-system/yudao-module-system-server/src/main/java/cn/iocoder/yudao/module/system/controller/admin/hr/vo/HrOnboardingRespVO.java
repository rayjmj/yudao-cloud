package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 入职审批 Response VO")
@Data
public class HrOnboardingRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "关联简历ID")
    private Long resumeId;

    @Schema(description = "候选人姓名")
    private String name;

    @Schema(description = "简历姓名（冗余）")
    private String resumeName;

    @Schema(description = "入职部门ID")
    private Long deptId;

    @Schema(description = "入职部门名称")
    private String deptName;

    @Schema(description = "入职岗位ID")
    private Long postId;

    @Schema(description = "入职岗位名称")
    private String postName;

    @Schema(description = "入职日期")
    private LocalDate entryDate;

    @Schema(description = "薪资（元/月）")
    private Integer salary;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态: 0待审批 1审批中 2已通过 3已驳回")
    private Integer status;

    @Schema(description = "BPM流程实例ID")
    private String processInstanceId;

    @Schema(description = "审批通过后生成的员工ID")
    private Long employeeId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
