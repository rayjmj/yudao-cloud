package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 会议参会人操作（静音/请出）请求 VO")
@Data
public class MeetingParticipantActionReqVO {

    @Schema(description = "会议 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "会议 ID 不能为空")
    private Long meetingId;

    @Schema(description = "参会人 identity（LiveKit 房间内标识，如 admin:123）", requiredMode = Schema.RequiredMode.REQUIRED, example = "admin:123")
    @NotNull(message = "参会人 identity 不能为空")
    private String participantIdentity;
}
