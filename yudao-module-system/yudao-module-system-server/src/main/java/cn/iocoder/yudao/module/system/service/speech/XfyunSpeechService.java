package cn.iocoder.yudao.module.system.service.speech;

import cn.iocoder.yudao.module.system.framework.speech.config.XfyunProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

/**
 * 讯飞语音听写（流式版）服务 - 语音转文字
 * <p>
 * 文档：https://www.xfyun.cn/doc/asr/voicedictation/API.html
 *
 * @author yudao
 */
@Service
@Slf4j
public class XfyunSpeechService {

    private static final String IAT_HOST = "iat-api.xfyun.cn";
    private static final String IAT_PATH = "/v2/iat";
    private static final String IAT_URL = "wss://" + IAT_HOST + IAT_PATH;
    private static final int FRAME_SIZE = 1280; // 每帧 40ms，16k pcm
    private static final int FRAME_INTERVAL_MS = 40;

    @Resource
    private XfyunProperties xfyunProperties;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 将 PCM 16k 单声道音频转为文字
     *
     * @param pcm16k 原始 PCM 数据（16k 采样率，16bit，单声道）
     * @return 识别出的文字，失败返回 null
     */
    public String recognizePcm16k(byte[] pcm16k) {
        if (!Boolean.TRUE.equals(xfyunProperties.getEnabled())
                || xfyunProperties.getAppId() == null || xfyunProperties.getAppId().isBlank()
                || xfyunProperties.getApiKey() == null || xfyunProperties.getApiKey().isBlank()
                || xfyunProperties.getApiSecret() == null || xfyunProperties.getApiSecret().isBlank()) {
            log.warn("[XfyunSpeech] 讯飞未配置或未启用，跳过语音识别");
            return null;
        }
        try {
            String authUrl = buildAuthUrl();
            var resultQueue = new ConcurrentLinkedQueue<String>();
            var done = new CompletableFuture<Boolean>();

            java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
            java.net.http.WebSocket webSocket = client.newWebSocketBuilder()
                    .buildAsync(URI.create(authUrl), new java.net.http.WebSocket.Listener() {
                        StringBuilder currentText = new StringBuilder();

                        @Override
                        public void onOpen(java.net.http.WebSocket webSocket) {
                            try {
                                int offset = 0;
                                boolean first = true;
                                while (offset < pcm16k.length) {
                                    int len = Math.min(FRAME_SIZE, pcm16k.length - offset);
                                    byte[] chunk = new byte[len];
                                    System.arraycopy(pcm16k, offset, chunk, 0, len);
                                    boolean isLast = offset + len >= pcm16k.length;
                                    String frame = first ? buildFirstFrame(chunk, isLast) : buildDataFrame(chunk, isLast);
                                    webSocket.sendText(frame, true);
                                    offset += len;
                                    first = false;
                                    if (!isLast && FRAME_INTERVAL_MS > 0) {
                                        Thread.sleep(FRAME_INTERVAL_MS);
                                    }
                                }
                                if (pcm16k.length == 0) {
                                    webSocket.sendText("{\"data\":{\"status\":2}}", true);
                                }
                            } catch (Exception e) {
                                log.error("[XfyunSpeech] 发送失败", e);
                                done.complete(false);
                            }
                        }

                        @Override
                        public CompletionStage<?> onText(java.net.http.WebSocket webSocket, CharSequence data, boolean last) {
                            try {
                                JsonNode root = objectMapper.readTree(data.toString());
                                int code = root.path("code").asInt(1);
                                if (code != 0) {
                                    log.warn("[XfyunSpeech] 讯飞返回错误: code={}, message={}", code, root.path("message").asText(""));
                                    done.complete(false);
                                    return CompletableFuture.completedStage(null);
                                }
                                JsonNode dataNode = root.path("data");
                                if (dataNode.isMissingNode()) return CompletableFuture.completedStage(null);
                                JsonNode result = dataNode.path("result");
                                if (result.isMissingNode()) return CompletableFuture.completedStage(null);
                                JsonNode ws = result.path("ws");
                                if (!ws.isArray()) return CompletableFuture.completedStage(null);
                                for (JsonNode w : ws) {
                                    JsonNode cw = w.path("cw");
                                    if (cw.isArray()) {
                                        for (JsonNode c : cw) {
                                            String txt = c.path("w").asText("");
                                            if (!txt.isEmpty()) {
                                                resultQueue.add(txt);
                                                currentText.append(txt);
                                            }
                                        }
                                    }
                                }
                                int status = dataNode.path("status").asInt(0);
                                if (status == 2) {
                                    done.complete(true);
                                }
                            } catch (Exception e) {
                                log.error("[XfyunSpeech] 解析响应失败", e);
                                done.complete(false);
                            }
                            return CompletableFuture.completedStage(null);
                        }

                        @Override
                        public CompletionStage<?> onClose(java.net.http.WebSocket webSocket, int statusCode, String reason) {
                            if (!done.isDone()) {
                                done.complete(statusCode == 1000);
                            }
                            return CompletableFuture.completedStage(null);
                        }

                        @Override
                        public void onError(java.net.http.WebSocket webSocket, Throwable error) {
                            log.error("[XfyunSpeech] WebSocket 错误", error);
                            done.complete(false);
                        }
                    })
                    .join();

            Boolean success = done.get(30, TimeUnit.SECONDS);
            webSocket.sendClose(java.net.http.WebSocket.NORMAL_CLOSURE, "done");

            if (Boolean.TRUE.equals(success) && !resultQueue.isEmpty()) {
                return String.join("", resultQueue);
            }
            return null;
        } catch (Exception e) {
            log.error("[XfyunSpeech] 语音识别失败", e);
            return null;
        }
    }

    private String buildAuthUrl() throws Exception {
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        String date = now.format(DateTimeFormatter.RFC_1123_DATE_TIME);
        String requestLine = "GET " + IAT_PATH + " HTTP/1.1";
        String signatureOrigin = "host: " + IAT_HOST + "\n" + "date: " + date + "\n" + requestLine;

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(xfyunProperties.getApiSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] signatureBytes = mac.doFinal(signatureOrigin.getBytes(StandardCharsets.UTF_8));
        String signature = Base64.getEncoder().encodeToString(signatureBytes);

        String authorizationOrigin = String.format(
                "api_key=\"%s\", algorithm=\"%s\", headers=\"%s\", signature=\"%s\"",
                xfyunProperties.getApiKey(), "hmac-sha256", "host date request-line", signature
        );
        String authorization = Base64.getEncoder().encodeToString(authorizationOrigin.getBytes(StandardCharsets.UTF_8));

        return IAT_URL + "?host=" + URLEncoder.encode(IAT_HOST, StandardCharsets.UTF_8)
                + "&date=" + URLEncoder.encode(date, StandardCharsets.UTF_8)
                + "&authorization=" + URLEncoder.encode(authorization, StandardCharsets.UTF_8);
    }

    private String buildFirstFrame(byte[] audio, boolean isLast) throws Exception {
        var root = objectMapper.createObjectNode();
        root.putObject("common").put("app_id", xfyunProperties.getAppId());
        root.putObject("business").put("language", "zh_cn").put("domain", "iat").put("accent", "mandarin");
        var data = root.putObject("data");
        data.put("status", isLast ? 2 : 0).put("format", "audio/L16;rate=16000").put("encoding", "raw")
                .put("audio", Base64.getEncoder().encodeToString(audio));
        return objectMapper.writeValueAsString(root);
    }

    private String buildDataFrame(byte[] audio, boolean isLast) throws Exception {
        String base64 = Base64.getEncoder().encodeToString(audio);
        var data = objectMapper.createObjectNode();
        data.put("status", isLast ? 2 : 1).put("format", "audio/L16;rate=16000").put("encoding", "raw").put("audio", base64);
        return "{\"data\":" + objectMapper.writeValueAsString(data) + "}";
    }
}
