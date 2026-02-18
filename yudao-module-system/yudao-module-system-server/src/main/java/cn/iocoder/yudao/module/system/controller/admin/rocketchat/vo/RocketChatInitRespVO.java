package cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * IM 聚合初始化接口响应：一次请求返回 token、会话列表、房间设置、群展示名，减少 App 端多次请求
 *
 * @author yudao
 */
@Schema(description = "IM 聚合初始化响应")
@Data
public class RocketChatInitRespVO {

    @Schema(description = "RC Token（authToken、userId、serverUrl）")
    private TokenInfo token;

    @Schema(description = "会话列表（subscriptions，含 lastMessage 预览）")
    private List<Map<String, Object>> subscriptions;

    @Schema(description = "房间设置（roomId -> mute/pin）")
    private Map<String, RoomSettingsInfo> roomSettings;

    @Schema(description = "群组展示名（roomId -> displayName）")
    private Map<String, String> groupDisplayNames;

    @Data
    public static class TokenInfo {
        private String authToken;
        private String userId;
        private String serverUrl;
    }

    @Data
    public static class RoomSettingsInfo {
        private Boolean mute;
        private Boolean pin;
    }
}
