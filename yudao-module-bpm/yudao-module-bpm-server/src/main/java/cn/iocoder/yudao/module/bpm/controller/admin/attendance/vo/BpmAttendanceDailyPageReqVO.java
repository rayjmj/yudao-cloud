package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 每日考勤汇总分页 Request VO")
@Data
public class BpmAttendanceDailyPageReqVO extends PageParam {

    @Schema(description = "员工 ID", example = "1")
    private Long userId;

    @Schema(description = "当日结果：0=正常，1=异常，2=休息，3=请假，4=出差", example = "0")
    private Integer result;

    @Schema(description = "考勤日期（起）", example = "2026-02-01")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate attendanceDateStart;

    @Schema(description = "考勤日期（止）", example = "2026-02-28")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate attendanceDateEnd;

}
