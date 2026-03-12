package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 会议录制开始 Response VO")
@Data
public class MeetingRecordingStartRespVO {

    @Schema(description = "Egress 任务ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "EG_xxx")
    private String egressId;
}
