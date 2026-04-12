package cn.iocoder.yudao.module.infra.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "管理后台 - 本周会议场次（周一至周日，本人预约）")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeetingBookingWeekCountRespVO {

    @Schema(description = "长度 7：索引 0=周一 … 6=周日，值为该日开始的会议场次数", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Integer> counts;
}
