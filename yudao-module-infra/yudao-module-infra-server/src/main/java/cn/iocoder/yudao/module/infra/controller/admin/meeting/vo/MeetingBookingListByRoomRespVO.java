package cn.iocoder.yudao.module.infra.controller.admin.meeting.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.TIME_ZONE_DEFAULT;

@Schema(description = "管理后台 - 按会议室+日期查询预约列表 Response VO（用于展示预订状态与时间）")
@Data
public class MeetingBookingListByRoomRespVO {

    @Schema(description = "预约编号")
    private Long id;
    @Schema(description = "预约人ID（用于前端区分「我的预定」）")
    private Long bookerId;
    @Schema(description = "会议主题")
    private String title;
    @Schema(description = "预约人姓名")
    private String bookerName;
    @Schema(description = "开始时间")
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND, timezone = TIME_ZONE_DEFAULT)
    private LocalDateTime startTime;
    @Schema(description = "结束时间")
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND, timezone = TIME_ZONE_DEFAULT)
    private LocalDateTime endTime;
    @Schema(description = "状态 0=已取消 1=已预约 2=已签到 3=已结束")
    private Integer status;
    @Schema(description = "关联的线上会议ID（有则显示加入线上会议入口）")
    private Long meetingId;
}
