package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "管理后台 - 入职审批新增 Request VO")
@Data
public class HrOnboardingSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "关联简历ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "关联简历ID不能为空")
    private Long resumeId;

    @Schema(description = "候选人姓名")
    private String name;

    @Schema(description = "入职部门")
    private Long deptId;

    @Schema(description = "入职岗位")
    private Long postId;

    @Schema(description = "入职日期")
    private LocalDate entryDate;

    @Schema(description = "薪资（元/月）")
    private Integer salary;

    @Schema(description = "备注")
    private String remark;

}
