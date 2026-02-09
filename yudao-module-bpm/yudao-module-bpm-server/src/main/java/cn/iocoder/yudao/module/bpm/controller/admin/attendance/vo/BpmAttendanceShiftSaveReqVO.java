package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;

@Schema(description = "管理后台 - 班次创建/修改 Request VO")
@Data
public class BpmAttendanceShiftSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "所属考勤组 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "所属考勤组不能为空")
    private Long groupId;

    @Schema(description = "班次名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "早班")
    @NotBlank(message = "班次名称不能为空")
    private String name;

    @Schema(description = "上班打卡时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "09:00")
    @NotNull(message = "上班打卡时间不能为空")
    private LocalTime checkInTime;

    @Schema(description = "最早可打卡时间", example = "07:00")
    private LocalTime checkInStart;

    @Schema(description = "最晚可打卡时间", example = "10:00")
    private LocalTime checkInEnd;

    @Schema(description = "下班打卡时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "18:00")
    @NotNull(message = "下班打卡时间不能为空")
    private LocalTime checkOutTime;

    @Schema(description = "最早可下班打卡时间", example = "17:00")
    private LocalTime checkOutStart;

    @Schema(description = "最晚可下班打卡时间", example = "23:00")
    private LocalTime checkOutEnd;

    @Schema(description = "迟到容忍分钟数", example = "5")
    private Integer lateMinutes;

    @Schema(description = "早退容忍分钟数", example = "5")
    private Integer earlyMinutes;

    @Schema(description = "弹性时间（分钟）", example = "30")
    private Integer flexibleMinutes;

    @Schema(description = "标准工时（小时）", example = "8.0")
    private BigDecimal workHours;

}
