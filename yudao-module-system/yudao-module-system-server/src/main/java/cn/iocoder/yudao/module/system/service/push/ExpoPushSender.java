package cn.iocoder.yudao.module.system.service.push;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Map;

/**
 * Expo 推送发送器（调用 Expo Push API）
 * <p>
 * 文档：https://docs.expo.dev/push-notifications/sending-notifications/
 * </p>
 *
 * @author Itabashi
 */
@Component
@Slf4j
public class ExpoPushSender {

    private static final String EXPO_PUSH_URL = "https://exp.host/--/api/v2/push/send";

    @Resource(name = "rocketChatRestTemplate")
    private RestTemplate restTemplate;

    @PostConstruct
    public void init() {
        if (this.restTemplate == null) {
            this.restTemplate = new RestTemplate();
        }
    }

    /**
     * 发送推送到指定 Token
     *
     * @param token Expo Push Token（ExponentPushToken[xxx]）
     * @param title 标题
     * @param body  内容
     * @param data  扩展数据（如 processInstanceId、taskId 供 App 跳转）
     * @return 是否发送成功
     */
    public boolean send(String token, String title, String body, Map<String, String> data) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            ExpoPushRequest request = new ExpoPushRequest();
            request.setTo(token);
            request.setTitle(title != null ? title : "");
            request.setBody(body != null ? body : "");
            request.setData(data != null ? data : Collections.emptyMap());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<ExpoPushRequest> entity = new HttpEntity<>(request, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(
                    EXPO_PUSH_URL,
                    Collections.singletonList(request),
                    String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                log.warn("[ExpoPushSender] Expo 返回非 2xx: {}", response.getBody());
                return false;
            }
            return true;
        } catch (Exception e) {
            log.warn("[ExpoPushSender] 发送 Expo 推送失败 token={}", token, e);
            return false;
        }
    }

    @Data
    public static class ExpoPushRequest {
        private String to;
        private String title;
        private String body;
        private Map<String, String> data;
    }
}
