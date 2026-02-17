package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 邀请入群 Request VO")
@Data
public class RocketChatGroupInviteReqVO {

    @Schema(description = "群房间 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "abc123")
    @NotNull(message = "群房间 ID 不能为空")
    private String roomId;

    @Schema(description = "被邀请的芋道用户 ID 列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "请选择要邀请的成员")
    private List<Long> memberUserIds;
}
