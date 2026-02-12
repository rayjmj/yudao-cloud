package cn.iocoder.yudao.module.infra.controller.admin.meeting.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 预约记录分页 Request VO")
@Data
public class MeetingBookingPageReqVO extends PageParam {

    @Schema(description = "会议室ID")
    private Long roomId;
    @Schema(description = "预约人ID（我的预约时传）")
    private Long bookerId;
    @Schema(description = "状态 0=已取消 1=已预约 2=已签到 3=已结束")
    private Integer status;
    @Schema(description = "开始时间（与结束时间一起构成查询时间范围）")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime startTime;
    @Schema(description = "结束时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime endTime;
}
