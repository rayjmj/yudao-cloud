package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Schema(description = "培训记录保存 Request VO")
@Data
public class HrTrainingRecordSaveReqVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "课程ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "课程ID不能为空")
    private Long courseId;
    @Schema(description = "员工ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "员工ID不能为空")
    private Long employeeId;
    @Schema(description = "出勤状态", example = "0")
    private Integer attendStatus;
    @Schema(description = "考核分数")
    private Integer score;
    @Schema(description = "反馈")
    private String feedback;
}
