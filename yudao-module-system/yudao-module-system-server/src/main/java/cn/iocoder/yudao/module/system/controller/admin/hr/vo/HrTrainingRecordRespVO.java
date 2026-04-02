package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Schema(description = "培训记录 Response VO")
@Data
public class HrTrainingRecordRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "课程ID")
    private Long courseId;
    @Schema(description = "员工ID")
    private Long employeeId;
    @Schema(description = "出勤状态", example = "0")
    private Integer attendStatus;
    @Schema(description = "考核分数")
    private Integer score;
    @Schema(description = "反馈")
    private String feedback;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
