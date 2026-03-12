package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 会议录制记录 Response VO")
@Data
public class MeetingRecordingRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "会议ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long meetingId;

    @Schema(description = "Egress 任务ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "EG_xxx")
    private String egressId;

    @Schema(description = "录制文件 URL")
    private String fileUrl;

    @Schema(description = "状态", example = "COMPLETED")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
