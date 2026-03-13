package cn.iocoder.yudao.module.system.service.livekit;

import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.module.infra.api.file.FileConfigApi;
import cn.iocoder.yudao.module.infra.api.file.dto.RecordingStorageS3ConfigDTO;
import cn.iocoder.yudao.module.system.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.system.framework.livekit.config.LiveKitProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

/**
 * LiveKit Egress API 实现（通过 HTTP Twirp 调用）
 *
 * @author yudao
 */
@Service
@Slf4j
public class LiveKitEgressServiceImpl implements LiveKitEgressService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Resource
    private LiveKitProperties properties;

    @Resource
    private LiveKitTokenService liveKitTokenService;

    @Resource
    private FileConfigApi fileConfigApi;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public String startRoomCompositeEgress(String roomName, Long meetingId, Long tenantId) {
        ensureEnabled();
        String baseUrl = toHttpBaseUrl();
        String token = liveKitTokenService.createEgressToken(roomName, 3600);

        try {
            String url = baseUrl + "/twirp/livekit.Egress/StartRoomCompositeEgress";
            ObjectNode body = OBJECT_MAPPER.createObjectNode();
            body.put("room_name", roomName);

            String pathPrefix = StringUtils.hasText(properties.getRecording().getPathPrefix())
                    ? properties.getRecording().getPathPrefix() : "meeting-recordings";
            String filepath = pathPrefix + "/" + tenantId + "/" + meetingId + "/{egress_id}.mp4";

            RecordingStorageS3ConfigDTO s3Config = fileConfigApi.getMasterS3ConfigForRecording().getData();
            if (s3Config != null && StringUtils.hasText(s3Config.getBucket())) {
                ObjectNode fileOutput = OBJECT_MAPPER.createObjectNode();
                fileOutput.put("filepath", filepath);

                ObjectNode s3 = OBJECT_MAPPER.createObjectNode();
                s3.put("access_key", s3Config.getAccessKey());
                s3.put("secret", s3Config.getAccessSecret());
                s3.put("bucket", s3Config.getBucket());
                if (StringUtils.hasText(s3Config.getRegion())) s3.put("region", s3Config.getRegion());
                if (StringUtils.hasText(s3Config.getEndpoint())) s3.put("endpoint", s3Config.getEndpoint());
                fileOutput.set("s3", s3);

                ArrayNode fileOutputs = OBJECT_MAPPER.createArrayNode();
                fileOutputs.add(fileOutput);
                body.set("file_outputs", fileOutputs);
            } else {
                ObjectNode fileOutput = OBJECT_MAPPER.createObjectNode();
                fileOutput.put("filepath", filepath);
                ArrayNode fileOutputs = OBJECT_MAPPER.createArrayNode();
                fileOutputs.add(fileOutput);
                body.set("file_outputs", fileOutputs);
            }

            HttpHeaders headers = createHeaders(token);
            HttpEntity<String> req = new HttpEntity<>(body.toString(), headers);
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, req, String.class);

            if (resp.getStatusCode() != HttpStatus.OK || !StringUtils.hasText(resp.getBody())) {
                throw new RuntimeException("StartRoomCompositeEgress failed: " + resp.getStatusCode());
            }

            JsonNode json = OBJECT_MAPPER.readTree(resp.getBody());
            String egressId = json.has("egress_id") ? json.get("egress_id").asText() : null;
            if (!StringUtils.hasText(egressId)) {
                throw new RuntimeException("Egress response missing egress_id");
            }
            log.info("[LiveKit Egress] started room={} meetingId={} egressId={}", roomName, meetingId, egressId);
            return egressId;
        } catch (Exception e) {
            log.error("[LiveKit Egress] startRoomCompositeEgress failed room={} msg={}", roomName, e.getMessage());
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MEETING_RECORDING_EGRESS_FAIL, e.getMessage());
        }
    }

    @Override
    public void stopEgress(String egressId) {
        ensureEnabled();
        String baseUrl = toHttpBaseUrl();
        String token = liveKitTokenService.createEgressToken("meet-egress", 300);

        try {
            String url = baseUrl + "/twirp/livekit.Egress/StopEgress";
            ObjectNode body = OBJECT_MAPPER.createObjectNode();
            body.put("egress_id", egressId);

            HttpHeaders headers = createHeaders(token);
            HttpEntity<String> req = new HttpEntity<>(body.toString(), headers);
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, req, String.class);

            if (resp.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("StopEgress failed: " + resp.getStatusCode());
            }
            log.info("[LiveKit Egress] stopped egressId={}", egressId);
        } catch (Exception e) {
            log.error("[LiveKit Egress] stopEgress failed egressId={} msg={}", egressId, e.getMessage());
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MEETING_RECORDING_EGRESS_FAIL, e.getMessage());
        }
    }

    @Override
    public EgressInfo getEgressInfo(String egressId) {
        ensureEnabled();
        String baseUrl = toHttpBaseUrl();
        String token = liveKitTokenService.createEgressToken("meet-egress", 300);

        try {
            String url = baseUrl + "/twirp/livekit.Egress/ListEgress";
            ObjectNode body = OBJECT_MAPPER.createObjectNode();
            body.put("egress_id", egressId);

            HttpHeaders headers = createHeaders(token);
            HttpEntity<String> req = new HttpEntity<>(body.toString(), headers);
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, req, String.class);

            if (resp.getStatusCode() != HttpStatus.OK || !StringUtils.hasText(resp.getBody())) {
                return new EgressInfo(egressId, false, null, "UNKNOWN");
            }

            JsonNode json = OBJECT_MAPPER.readTree(resp.getBody());
            JsonNode items = json.get("items");
            if (items == null || !items.isArray() || items.size() == 0) {
                return new EgressInfo(egressId, false, null, "COMPLETED");
            }
            JsonNode info = items.get(0);
            int status = info.has("status") ? info.get("status").asInt(0) : 0;
            boolean running = (status == 0 || status == 1 || status == 2);
            String fileUrl = null;
            JsonNode fileResults = info.get("file_results");
            if (fileResults != null && fileResults.isArray() && fileResults.size() > 0) {
                JsonNode fr = fileResults.get(0);
                if (fr.has("filename")) {
                    fileUrl = fr.get("filename").asText(null);
                }
            }
            return new EgressInfo(egressId, running, fileUrl, String.valueOf(status));
        } catch (Exception e) {
            log.warn("[LiveKit Egress] getEgressInfo failed egressId={} msg={}", egressId, e.getMessage());
            return new EgressInfo(egressId, false, null, "UNKNOWN");
        }
    }

    private void ensureEnabled() {
        if (!Boolean.TRUE.equals(properties.getEnabled())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_DISABLED);
        }
        if (!StringUtils.hasText(properties.getApiKey()) || !StringUtils.hasText(properties.getApiSecret())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_NOT_CONFIGURED);
        }
    }

    private String toHttpBaseUrl() {
        String url = properties.getServerUrl();
        if (!StringUtils.hasText(url)) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_NOT_CONFIGURED);
        }
        url = url.trim();
        if (url.startsWith("ws://")) {
            return "http://" + url.substring(5).replaceAll("/$", "");
        }
        if (url.startsWith("wss://")) {
            return "https://" + url.substring(6).replaceAll("/$", "");
        }
        return url.replaceAll("/$", "");
    }

    private HttpHeaders createHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + token);
        return headers;
    }
}
