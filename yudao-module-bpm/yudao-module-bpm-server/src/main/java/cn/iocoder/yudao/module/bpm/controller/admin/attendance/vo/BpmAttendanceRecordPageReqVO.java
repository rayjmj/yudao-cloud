package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 打卡记录分页 Request VO")
@Data
public class BpmAttendanceRecordPageReqVO extends PageParam {

    @Schema(description = "员工 ID", example = "1")
    private Long userId;

    @Schema(description = "打卡类型：1=上班，2=下班，3=外出，4=外出返回", example = "1")
    private Integer type;

    @Schema(description = "打卡状态：0=正常，1=迟到，2=早退，3=缺卡，4=补卡，5=外勤", example = "0")
    private Integer status;

    @Schema(description = "考勤日期（起）", example = "2026-02-01")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate attendanceDateStart;

    @Schema(description = "考勤日期（止）", example = "2026-02-28")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate attendanceDateEnd;

}
