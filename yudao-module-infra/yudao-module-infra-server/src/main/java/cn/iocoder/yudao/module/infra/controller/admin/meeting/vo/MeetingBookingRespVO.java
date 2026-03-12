package cn.iocoder.yudao.module.infra.controller.admin.meeting.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.TIME_ZONE_DEFAULT;

@Schema(description = "管理后台 - 预约记录 Response VO")
@Data
public class MeetingBookingRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "会议室ID")
    private Long roomId;
    @Schema(description = "会议室名称")
    private String roomName;
    @Schema(description = "会议主题")
    private String title;
    @Schema(description = "预约人ID")
    private Long bookerId;
    @Schema(description = "预约人姓名")
    private String bookerName;
    @Schema(description = "开始时间")
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND, timezone = TIME_ZONE_DEFAULT)
    private LocalDateTime startTime;
    @Schema(description = "结束时间")
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND, timezone = TIME_ZONE_DEFAULT)
    private LocalDateTime endTime;
    @Schema(description = "重复类型")
    private Integer repeatType;
    @Schema(description = "重复结束日期")
    private java.time.LocalDate repeatEndDate;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "关联的线上会议ID")
    private Long meetingId;
    @Schema(description = "创建时间")
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND, timezone = TIME_ZONE_DEFAULT)
    private LocalDateTime createTime;
}
