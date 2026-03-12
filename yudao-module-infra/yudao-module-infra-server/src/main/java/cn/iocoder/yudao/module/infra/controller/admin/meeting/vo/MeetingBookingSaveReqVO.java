package cn.iocoder.yudao.module.infra.controller.admin.meeting.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.TIME_ZONE_DEFAULT;

@Schema(description = "管理后台 - 预约新增/修改 Request VO")
@Data
public class MeetingBookingSaveReqVO {

    @Schema(description = "预约编号（更新时必填）")
    private Long id;
    @Schema(description = "会议室ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "会议室不能为空")
    private Long roomId;
    @Schema(description = "会议主题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "会议主题不能为空")
    private String title;
    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-02-12 09:00:00")
    @NotNull(message = "开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;
    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-02-12 11:00:00")
    @NotNull(message = "结束时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;
    @Schema(description = "重复类型 0=不重复 1=每天 2=每周 3=每月")
    private Integer repeatType;
    @Schema(description = "重复结束日期")
    private java.time.LocalDate repeatEndDate;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "是否同步创建线上会议（勾选时创建 system_meeting 并关联）")
    private Boolean syncCreateOnline;
}
