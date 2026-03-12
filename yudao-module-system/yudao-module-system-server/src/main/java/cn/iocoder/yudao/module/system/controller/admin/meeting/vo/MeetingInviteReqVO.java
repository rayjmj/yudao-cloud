package cn.iocoder.yudao.module.system.controller.admin.meeting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 邀请参会人 Request VO")
@Data
public class MeetingInviteReqVO {

    @Schema(description = "会议 ID", required = true, example = "1")
    @NotNull(message = "会议 ID 不能为空")
    private Long meetingId;

    @Schema(description = "被邀请用户 ID 列表", required = true, example = "[1, 2, 3]")
    @NotEmpty(message = "被邀请用户列表不能为空")
    private List<Long> userIds;
}
