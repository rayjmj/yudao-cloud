package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - Rocket.Chat Token Response VO")
@Data
public class RocketChatTokenRespVO {

    @Schema(description = "RC 认证 Token", requiredMode = Schema.RequiredMode.REQUIRED, example = "9HqLlyZOugoStsXCUfD_0YdwnNnunAJF8V47U3QHXSq")
    private String authToken;
    @Schema(description = "RC 用户 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "aobEdbYhXfu5hkeqG")
    private String userId;
    @Schema(description = "Rocket.Chat 服务根地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://chat.example.com")
    private String serverUrl;
}
