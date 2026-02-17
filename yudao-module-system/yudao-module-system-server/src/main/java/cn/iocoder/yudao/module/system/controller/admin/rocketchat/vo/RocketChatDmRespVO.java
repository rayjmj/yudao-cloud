package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 创建 DM 私聊响应")
@Data
public class RocketChatDmRespVO {

    @Schema(description = "DM 房间 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "abc123")
    private String roomId;

    @Schema(description = "对方显示名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String displayName;
}
