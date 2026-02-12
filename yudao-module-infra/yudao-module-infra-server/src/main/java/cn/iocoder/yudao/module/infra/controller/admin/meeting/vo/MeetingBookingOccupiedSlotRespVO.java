package cn.iocoder.yudao.module.infra.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 已占用时段（用于可选时段计算，前端可据此禁用时间选择）")
@Data
public class MeetingBookingOccupiedSlotRespVO {

    @Schema(description = "开始时间")
    private LocalDateTime startTime;
    @Schema(description = "结束时间")
    private LocalDateTime endTime;
}
