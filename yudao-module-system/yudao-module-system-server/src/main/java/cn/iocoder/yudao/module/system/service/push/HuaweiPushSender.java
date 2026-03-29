package cn.iocoder.yudao.module.system.service.push;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.system.framework.push.config.PushHuaweiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 华为 Push Kit 推送发送器（鸿蒙端）
 * <p>
 * 文档：https://developer.huawei.com/consumer/cn/doc/HMSCore-References-V5/send-message-0000001050046195-V5
 * OAuth：https://oauth-login.cloud.huawei.com/oauth2/v3/token
 * 发送：https://push-api.cloud.huawei.com/v1/{appId}/messages:send
 * </p>
 *
 * @author Itabashi
 */
@Component
@Slf4j
public class HuaweiPushSender {

    private static final String OAUTH_URL = "https://oauth-login.cloud.huawei.com/oauth2/v3/token";
    private static final String PUSH_URL_TEMPLATE = "https://push-api.cloud.huawei.com/v1/%s/messages:send";

    @Resource
    private PushHuaweiProperties pushHuaweiProperties;

    @Resource(name = "rocketChatRestTemplate")
    private RestTemplate restTemplate;

    private volatile String cachedAccessToken;
    private volatile long tokenExpireAt;

    /**
     * 发送推送到指定 Token（鸿蒙设备）
     *
     * @param token 华为 Push Token（鸿蒙 App 通过 Push Kit 获取）
     * @param title 标题
     * @param body  内容
     * @param data  扩展数据（如 processInstanceId、taskId、rid 供 App 点击跳转）
     * @return 是否发送成功
     */
    public boolean send(String token, String title, String body, Map<String, String> data) {
        if (token == null || token.isBlank()) {
            return false;
        }
        if (!Boolean.TRUE.equals(pushHuaweiProperties.getEnabled())
                || pushHuaweiProperties.getClientId() == null
                || pushHuaweiProperties.getClientId().isBlank()
                || pushHuaweiProperties.getClientSecret() == null
                || pushHuaweiProperties.getClientSecret().isBlank()
                || pushHuaweiProperties.getAppId() == null
                || pushHuaweiProperties.getAppId().isBlank()) {
            log.debug("[HuaweiPushSender] 华为推送未配置或未启用，跳过");
            return false;
        }
        try {
            String accessToken = getAccessToken();
            if (accessToken == null) {
                return false;
            }
            String url = String.format(PUSH_URL_TEMPLATE, pushHuaweiProperties.getAppId());
            Map<String, Object> message = buildMessage(token, title, body, data);
            Map<String, Object> bodyMap = Map.of("message", message);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);

            HttpEntity<String> entity = new HttpEntity<>(JsonUtils.toJsonString(bodyMap), headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.debug("[HuaweiPushSender] 华为推送已发送 token={}", token.substring(0, Math.min(20, token.length())) + "...");
                return true;
            }
            log.warn("[HuaweiPushSender] 华为推送返回非 2xx: {}", response.getBody());
            return false;
        } catch (Exception e) {
            log.warn("[HuaweiPushSender] 发送华为推送失败 token={}...", token.substring(0, Math.min(20, token.length())), e);
            return false;
        }
    }

    private Map<String, Object> buildMessage(String token, String title, String body, Map<String, String> data) {
        Map<String, Object> notification = Map.of(
                "title", title != null ? title : "",
                "body", body != null ? body : ""
        );
        // type 3：打开应用；action 指定鸿蒙端 EntryAbility skill，冷启动时系统将 data 传给 onNewWant
        Map<String, Object> clickAction = new java.util.HashMap<>();
        clickAction.put("type", 3);
        clickAction.put("action", "com.yudao.app.push.click");
        Map<String, Object> android = Map.of(
                "urgency", "NORMAL",
                "ttl", "86400s",
                "notification", Map.of(
                        "title", title != null ? title : "",
                        "body", body != null ? body : "",
                        "click_action", clickAction
                )
        );
        Map<String, Object> msg = new java.util.HashMap<>();
        msg.put("notification", notification);
        msg.put("android", android);
        msg.put("token", List.of(token.trim()));
        if (data != null && !data.isEmpty()) {
            msg.put("data", JsonUtils.toJsonString(data));
        }
        return msg;
    }

    private synchronized String getAccessToken() {
        if (cachedAccessToken != null && System.currentTimeMillis() < tokenExpireAt - 60000) {
            return cachedAccessToken;
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("grant_type", "client_credentials");
            params.add("client_id", pushHuaweiProperties.getClientId());
            params.add("client_secret", pushHuaweiProperties.getClientSecret());

            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(OAUTH_URL, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                log.warn("[HuaweiPushSender] OAuth 获取 token 失败: {}", response.getBody());
                return null;
            }
            JsonNode node = JsonUtils.parseTree(response.getBody());
            JsonNode accessTokenNode = node.path("access_token");
            String accessToken = (accessTokenNode.isMissingNode() || accessTokenNode.isNull())
                    ? null : accessTokenNode.asText();
            int expiresIn = node.path("expires_in").asInt(3600);
            if (accessToken == null || accessToken.isBlank()) {
                return null;
            }
            cachedAccessToken = accessToken;
            tokenExpireAt = System.currentTimeMillis() + expiresIn * 1000L;
            return cachedAccessToken;
        } catch (Exception e) {
            log.warn("[HuaweiPushSender] OAuth 获取 token 异常", e);
            return null;
        }
    }
}
