package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "管理后台 - 会议录制停止 Request VO")
@Data
public class MeetingRecordingStopReqVO {

    @Schema(description = "Egress 任务ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "EG_xxx")
    @NotBlank(message = "egressId 不能为空")
    private String egressId;
}
