package cn.iocoder.yudao.module.system.service.livekit;

import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.module.system.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.system.framework.livekit.config.LiveKitProperties;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * LiveKit 访问 Token 生成服务实现
 *
 * <p>说明：
 * <ul>
 *   <li>严格校验 roomName / identity 合法性，避免生成异常 Token；</li>
 *   <li>对 ttl 做上下限保护，防止误传导致极长或极短有效期；</li>
 *   <li>只在 {@link LiveKitProperties#getEnabled()} 为 true 且配置完整时工作。</li>
 * </ul>
 * </p>
 *
 * @author yudao
 */
@Service
@Slf4j
public class LiveKitTokenServiceImpl implements LiveKitTokenService {

    private static final long TTL_MIN_SECONDS = 60;       // 最小 1 分钟
    private static final long TTL_MAX_SECONDS = 86400;    // 最大 24 小时

    /**
     * roomName/identity 允许的最大长度，防止恶意输入撑爆 JWT
     */
    private static final int MAX_NAME_LENGTH = 128;

    /**
     * roomName/identity 允许的字符（字母、数字、部分符号），尽量与 LiveKit 建议一致
     */
    private static final String NAME_PATTERN = "^[a-zA-Z0-9_\\-:@.]+$";

    @Resource
    private LiveKitProperties properties;

    @Override
    public String createJoinToken(String roomName,
                                  String identity,
                                  long ttlSeconds,
                                  boolean canPublish,
                                  boolean canSubscribe,
                                  boolean canPublishData) {
        if (!Boolean.TRUE.equals(properties.getEnabled())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_DISABLED);
        }
        String apiKey = properties.getApiKey();
        String apiSecret = properties.getApiSecret();
        if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(apiSecret)) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_NOT_CONFIGURED);
        }

        String safeRoomName = normalizeName(roomName, "roomName");
        String safeIdentity = normalizeName(identity, "identity");

        long safeTtl = normalizeTtl(ttlSeconds);

        Instant now = Instant.now();
        Instant exp = now.plusSeconds(safeTtl);

        // video grants
        Map<String, Object> videoGrant = new HashMap<>();
        videoGrant.put("roomJoin", true);
        videoGrant.put("room", safeRoomName);
        videoGrant.put("canPublish", canPublish);
        videoGrant.put("canSubscribe", canSubscribe);
        videoGrant.put("canPublishData", canPublishData);
        videoGrant.put("canUpdateOwnMetadata", true);  // 举手等 participant attributes 需要

        try {
            return JWT.create()
                    .withIssuer(apiKey)
                    .withSubject(safeIdentity)
                    .withIssuedAt(java.util.Date.from(now))
                    .withExpiresAt(java.util.Date.from(exp))
                    .withClaim("video", videoGrant)
                    .sign(Algorithm.HMAC256(apiSecret));
        } catch (Exception e) {
            log.error("[LiveKit] 生成 Token 失败 roomName={} identity={} msg={}", safeRoomName, safeIdentity, e.getMessage());
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_TOKEN_GENERATE_FAIL, e.getMessage());
        }
    }

    @Override
    public String createRoomAdminToken(String roomName, long ttlSeconds) {
        if (!Boolean.TRUE.equals(properties.getEnabled())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_DISABLED);
        }
        String apiKey = properties.getApiKey();
        String apiSecret = properties.getApiSecret();
        if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(apiSecret)) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_NOT_CONFIGURED);
        }
        String safeRoomName = normalizeName(roomName, "roomName");
        long safeTtl = normalizeTtl(ttlSeconds);
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(safeTtl);
        Map<String, Object> videoGrant = new HashMap<>();
        videoGrant.put("roomJoin", true);
        videoGrant.put("room", safeRoomName);
        videoGrant.put("roomAdmin", true);
        videoGrant.put("canPublish", true);
        videoGrant.put("canSubscribe", true);
        videoGrant.put("canPublishData", true);
        try {
            return JWT.create()
                    .withIssuer(apiKey)
                    .withSubject("admin:room-service")
                    .withIssuedAt(java.util.Date.from(now))
                    .withExpiresAt(java.util.Date.from(exp))
                    .withClaim("video", videoGrant)
                    .sign(Algorithm.HMAC256(apiSecret));
        } catch (Exception e) {
            log.error("[LiveKit] 生成 RoomAdmin Token 失败 roomName={} msg={}", safeRoomName, e.getMessage());
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_TOKEN_GENERATE_FAIL, e.getMessage());
        }
    }

    @Override
    public String createEgressToken(String roomName, long ttlSeconds) {
        if (!Boolean.TRUE.equals(properties.getEnabled())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_DISABLED);
        }
        String apiKey = properties.getApiKey();
        String apiSecret = properties.getApiSecret();
        if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(apiSecret)) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_NOT_CONFIGURED);
        }
        String safeRoomName = normalizeName(roomName, "roomName");
        long safeTtl = normalizeTtl(ttlSeconds);
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(safeTtl);
        Map<String, Object> videoGrant = new HashMap<>();
        videoGrant.put("roomJoin", true);
        videoGrant.put("room", safeRoomName);
        videoGrant.put("roomAdmin", true);
        videoGrant.put("roomRecord", true);
        videoGrant.put("canPublish", true);
        videoGrant.put("canSubscribe", true);
        videoGrant.put("canPublishData", true);
        try {
            return JWT.create()
                    .withIssuer(apiKey)
                    .withSubject("admin:egress-service")
                    .withIssuedAt(java.util.Date.from(now))
                    .withExpiresAt(java.util.Date.from(exp))
                    .withClaim("video", videoGrant)
                    .sign(Algorithm.HMAC256(apiSecret));
        } catch (Exception e) {
            log.error("[LiveKit] 生成 Egress Token 失败 roomName={} msg={}", safeRoomName, e.getMessage());
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_TOKEN_GENERATE_FAIL, e.getMessage());
        }
    }

    private String normalizeName(String name, String fieldName) {
        if (!StringUtils.hasText(name)) {
            throw ServiceExceptionUtil.exception(
                    "roomName".equals(fieldName) ? ErrorCodeConstants.LIVEKIT_ROOM_NAME_INVALID : ErrorCodeConstants.LIVEKIT_IDENTITY_INVALID);
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            trimmed = trimmed.substring(0, MAX_NAME_LENGTH);
            log.warn("[LiveKit] {} too long, truncated to {} chars: {}", fieldName, MAX_NAME_LENGTH, trimmed);
        }
        if (!trimmed.matches(NAME_PATTERN)) {
            throw ServiceExceptionUtil.exception(
                    "roomName".equals(fieldName) ? ErrorCodeConstants.LIVEKIT_ROOM_NAME_INVALID : ErrorCodeConstants.LIVEKIT_IDENTITY_INVALID);
        }
        return trimmed;
    }

    private long normalizeTtl(long ttlSeconds) {
        long ttl = ttlSeconds <= 0 ? 3600 : ttlSeconds;
        if (ttl < TTL_MIN_SECONDS) {
            log.warn("[LiveKit] ttlSeconds {} too small, use {} instead", ttlSeconds, TTL_MIN_SECONDS);
            ttl = TTL_MIN_SECONDS;
        } else if (ttl > TTL_MAX_SECONDS) {
            log.warn("[LiveKit] ttlSeconds {} too large, use {} instead", ttlSeconds, TTL_MAX_SECONDS);
            ttl = TTL_MAX_SECONDS;
        }
        return ttl;
    }
}

