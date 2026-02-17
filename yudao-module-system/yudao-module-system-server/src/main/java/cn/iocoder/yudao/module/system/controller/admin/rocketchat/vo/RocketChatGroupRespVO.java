package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 创建群聊响应")
@Data
public class RocketChatGroupRespVO {

    @Schema(description = "群房间 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "abc123")
    private String roomId;

    @Schema(description = "群名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "项目组")
    private String name;
}
