package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Schema(description = "招聘需求保存 Request VO")
@Data
public class HrRecruitmentDemandSaveReqVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "岗位名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "岗位名称不能为空")
    private String positionName;
    @Schema(description = "部门ID")
    private Long deptId;
    @Schema(description = "招聘人数")
    private Integer count;
    @Schema(description = "岗位要求")
    private String requirements;
    @Schema(description = "截止日期")
    private LocalDate deadline;
    @Schema(description = "招聘负责人ID")
    private Long recruiterId;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "BPM审批ID")
    private String processInstanceId;
}
