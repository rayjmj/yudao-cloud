package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "招聘需求 Response VO")
@Data
public class HrRecruitmentDemandRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "岗位名称")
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
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
