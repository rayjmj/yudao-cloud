package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Schema(description = "培训计划保存 Request VO")
@Data
public class HrTrainingPlanSaveReqVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "计划名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "计划名称不能为空")
    private String name;
    @Schema(description = "目标对象")
    private String targetAudience;
    @Schema(description = "开始日期")
    private LocalDate startDate;
    @Schema(description = "结束日期")
    private LocalDate endDate;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
}
