package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 会议纪要 Response VO")
@Data
public class MeetingSummaryRespVO {

    private Long id;
    private Long meetingId;
    private String language;
    private String summary;
    private String decisions;
    private String actionItems;
    private String generatedBy;
    private LocalDateTime generatedAt;
}
