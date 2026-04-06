package cn.iocoder.yudao.module.bpm.api.attendance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 考勤月度汇总 DTO（跨模块 RPC 使用）
 */
@Data
@Schema(description = "考勤月度汇总")
public class BpmAttendanceMonthlySummaryDTO {

    @Schema(description = "员工 userId")
    private Long userId;

    @Schema(description = "迟到次数")
    private Integer lateCount;

    @Schema(description = "早退次数")
    private Integer earlyLeaveCount;

    @Schema(description = "旷工天数")
    private Integer absentDays;

    @Schema(description = "请假天数")
    private Integer leaveDays;

    @Schema(description = "出差天数")
    private Integer businessTripDays;

    @Schema(description = "加班总时长（小时）")
    private BigDecimal overtimeHours;

    @Schema(description = "实际出勤天数")
    private Integer actualWorkDays;

}
