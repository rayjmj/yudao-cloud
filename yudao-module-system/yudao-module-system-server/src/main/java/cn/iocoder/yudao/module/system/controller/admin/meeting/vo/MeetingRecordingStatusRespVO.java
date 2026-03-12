package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 会议录制状态 Response VO")
@Data
public class MeetingRecordingStatusRespVO {

    @Schema(description = "Egress 任务ID", example = "EG_xxx")
    private String egressId;

    @Schema(description = "是否正在录制", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean running;

    @Schema(description = "录制文件 URL（完成后可用）")
    private String fileUrl;
}
