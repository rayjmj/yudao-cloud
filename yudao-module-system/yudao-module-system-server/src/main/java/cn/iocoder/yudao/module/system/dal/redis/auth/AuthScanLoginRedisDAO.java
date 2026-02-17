package cn.iocoder.yudao.module.system.dal.redis.auth;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.system.dal.redis.RedisKeyConstants.AUTH_SCAN_LOGIN_TICKET;

/**
 * App 扫码登录 Ticket 的 RedisDAO
 */
@Repository
public class AuthScanLoginRedisDAO {

    private static final long TICKET_EXPIRE_MINUTES = 5;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public void set(String ticketId, AuthScanLoginTicket ticket) {
        String key = formatKey(ticketId);
        stringRedisTemplate.opsForValue().set(key, JsonUtils.toJsonString(ticket), TICKET_EXPIRE_MINUTES, TimeUnit.MINUTES);
    }

    public AuthScanLoginTicket get(String ticketId) {
        String key = formatKey(ticketId);
        String json = stringRedisTemplate.opsForValue().get(key);
        return JsonUtils.parseObject(json, AuthScanLoginTicket.class);
    }

    public void delete(String ticketId) {
        stringRedisTemplate.delete(formatKey(ticketId));
    }

    private static String formatKey(String ticketId) {
        return String.format(AUTH_SCAN_LOGIN_TICKET, ticketId);
    }

    public static class AuthScanLoginTicket {
        /** 状态：waiting 等待扫描 | scanned 已扫描 | confirmed 已确认 */
        private String status = "waiting";
        private String accessToken;
        private String refreshToken;
        private Long userId;
        private String expiresTime;

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getExpiresTime() { return expiresTime; }
        public void setExpiresTime(String expiresTime) { this.expiresTime = expiresTime; }
    }
}
