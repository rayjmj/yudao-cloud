package cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 补卡申请创建 Request VO")
@Data
public class BpmAttendanceCorrectionCreateReqVO {

    @Schema(description = "补卡日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-02-06")
    @NotNull(message = "补卡日期不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate attendanceDate;

    @Schema(description = "补卡类型：1=上班补卡，2=下班补卡", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "补卡类型不能为空")
    private Integer type;

    @Schema(description = "补卡时间（声称的打卡时间）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "补卡时间不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime correctionTime;

    @Schema(description = "补卡原因", requiredMode = Schema.RequiredMode.REQUIRED, example = "忘记打卡")
    @NotEmpty(message = "补卡原因不能为空")
    private String reason;

}
