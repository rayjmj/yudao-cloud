package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 月度考勤报表 Response VO")
@Data
@ExcelIgnoreUnannotated
public class BpmAttendanceMonthlyReportRespVO {

    @Schema(description = "员工 ID")
    private Long userId;

    @Schema(description = "员工姓名")
    @ExcelProperty("员工")
    private String userName;

    @Schema(description = "部门名称")
    @ExcelProperty("部门")
    private String deptName;

    @Schema(description = "应出勤(天)")
    @ExcelProperty("应出勤(天)")
    private Integer shouldDays;

    @Schema(description = "实出勤(天)")
    @ExcelProperty("实出勤(天)")
    private Integer actualDays;

    @Schema(description = "正常(天)")
    @ExcelProperty("正常(天)")
    private Integer normalDays;

    @Schema(description = "迟到(次)")
    @ExcelProperty("迟到(次)")
    private Integer lateTimes;

    @Schema(description = "早退(次)")
    @ExcelProperty("早退(次)")
    private Integer earlyTimes;

    @Schema(description = "缺卡(次)")
    @ExcelProperty("缺卡(次)")
    private Integer missTimes;

    @Schema(description = "旷工(天)")
    @ExcelProperty("旷工(天)")
    private Integer absentDays;

    @Schema(description = "补卡(次)")
    @ExcelProperty("补卡(次)")
    private Integer correctionTimes;

    @Schema(description = "外勤(次)")
    @ExcelProperty("外勤(次)")
    private Integer outsideTimes;

    @Schema(description = "加班(h)")
    @ExcelProperty("加班(h)")
    private BigDecimal overtimeHours;

    @Schema(description = "工作时长(h)")
    @ExcelProperty("工作时长(h)")
    private BigDecimal totalWorkHours;

}
