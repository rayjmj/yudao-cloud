package cn.iocoder.yudao.module.system.service.livekit;

import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.module.system.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.system.framework.livekit.config.LiveKitProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

/**
 * LiveKit Room API 实现（通过 HTTP Twirp 调用）
 *
 * <p>LiveKit Room Service API: https://docs.livekit.io/reference/server/server-apis/</p>
 *
 * @author yudao
 */
@Service
@Slf4j
public class LiveKitRoomServiceImpl implements LiveKitRoomService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Resource
    private LiveKitProperties properties;

    @Resource
    private LiveKitTokenService liveKitTokenService;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void muteParticipant(String roomName, String participantIdentity) {
        ensureEnabled();
        String baseUrl = toHttpBaseUrl();
        String token = liveKitTokenService.createRoomAdminToken(roomName, 300);

        try {
            // 1. ListParticipants 获取该参会人的 track_sid
            String listUrl = baseUrl + "/twirp/livekit.RoomService/ListParticipants";
            ObjectNode listBody = OBJECT_MAPPER.createObjectNode();
            listBody.put("room", roomName);

            HttpHeaders headers = createHeaders(token);
            HttpEntity<String> listReq = new HttpEntity<>(listBody.toString(), headers);
            ResponseEntity<String> listResp = restTemplate.exchange(listUrl, HttpMethod.POST, listReq, String.class);

            if (listResp.getStatusCode() != HttpStatus.OK || !StringUtils.hasText(listResp.getBody())) {
                throw new RuntimeException("ListParticipants failed: " + listResp.getStatusCode());
            }

            JsonNode listJson = OBJECT_MAPPER.readTree(listResp.getBody());
            JsonNode participants = listJson.get("participants");
            if (participants == null || !participants.isArray()) {
                log.warn("[LiveKit] no participants in room={}", roomName);
                return;
            }

            String trackSid = null;
            for (JsonNode p : participants) {
                String identity = p.has("identity") ? p.get("identity").asText() : "";
                if (participantIdentity.equals(identity)) {
                    JsonNode tracks = p.has("tracks") ? p.get("tracks") : p.get("track_published_info");
                    if (tracks != null && tracks.isArray()) {
                        for (JsonNode t : tracks) {
                            boolean isAudio = false;
                            if (t.has("type")) {
                                JsonNode typeNode = t.get("type");
                                if (typeNode.isInt()) {
                                    isAudio = (typeNode.asInt() == 1);
                                } else if (typeNode.isTextual()) {
                                    isAudio = "TYPE_AUDIO".equals(typeNode.asText());
                                }
                            }
                            if (isAudio && t.has("sid")) {
                                trackSid = t.get("sid").asText();
                                break;
                            }
                        }
                    }
                    break;
                }
            }

            if (!StringUtils.hasText(trackSid)) {
                log.warn("[LiveKit] no audio track found for participant={} in room={}", participantIdentity, roomName);
                throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_ROOM_API_FAIL, "未找到该参会人的麦克风轨道");
            }

            // 2. MutePublishedTrack
            String muteUrl = baseUrl + "/twirp/livekit.RoomService/MutePublishedTrack";
            ObjectNode muteBody = OBJECT_MAPPER.createObjectNode();
            muteBody.put("room", roomName);
            muteBody.put("participant_identity", participantIdentity);
            muteBody.put("track_sid", trackSid);
            muteBody.put("muted", true);

            HttpEntity<String> muteReq = new HttpEntity<>(muteBody.toString(), headers);
            ResponseEntity<String> muteResp = restTemplate.exchange(muteUrl, HttpMethod.POST, muteReq, String.class);

            if (muteResp.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("MutePublishedTrack failed: " + muteResp.getStatusCode());
            }
            log.info("[LiveKit] muted participant={} in room={}", participantIdentity, roomName);
        } catch (Exception e) {
            log.error("[LiveKit] muteParticipant failed room={} identity={} msg={}", roomName, participantIdentity, e.getMessage());
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_ROOM_API_FAIL, e.getMessage());
        }
    }

    @Override
    public void removeParticipant(String roomName, String participantIdentity) {
        ensureEnabled();
        String baseUrl = toHttpBaseUrl();
        String token = liveKitTokenService.createRoomAdminToken(roomName, 300);

        try {
            String url = baseUrl + "/twirp/livekit.RoomService/RemoveParticipant";
            ObjectNode body = OBJECT_MAPPER.createObjectNode();
            body.put("room", roomName);
            body.put("participant_identity", participantIdentity);

            HttpHeaders headers = createHeaders(token);
            HttpEntity<String> req = new HttpEntity<>(body.toString(), headers);
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, req, String.class);

            if (resp.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("RemoveParticipant failed: " + resp.getStatusCode());
            }
            log.info("[LiveKit] removed participant={} from room={}", participantIdentity, roomName);
        } catch (Exception e) {
            log.error("[LiveKit] removeParticipant failed room={} identity={} msg={}", roomName, participantIdentity, e.getMessage());
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_ROOM_API_FAIL, e.getMessage());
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
