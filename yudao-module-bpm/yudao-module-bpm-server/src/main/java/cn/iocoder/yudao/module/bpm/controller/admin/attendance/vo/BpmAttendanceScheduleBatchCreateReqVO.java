package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "管理后台 - 排班创建 Request VO")
@Data
public class BpmAttendanceScheduleBatchCreateReqVO {

    @Schema(description = "考勤组 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "考勤组不能为空")
    private Long groupId;

    @Schema(description = "员工 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "员工不能为空")
    private Long userId;

    @Schema(description = "排班日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-02-07")
    @NotNull(message = "排班日期不能为空")
    private LocalDate scheduleDate;

    @Schema(description = "班次 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "班次不能为空")
    private Long shiftId;

}
