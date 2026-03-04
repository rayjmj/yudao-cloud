package cn.iocoder.yudao.module.system.dal.redis.dataease;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.system.dal.redis.RedisKeyConstants.AUTH_DATAEASE_OIDC_STATE;

/**
 * DataEase OIDC state/nonce 缓存
 */
@Repository
public class DataEaseOidcStateRedisDAO {

    private static final long EXPIRE_MINUTES = 10;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public void set(String state, OidcStateTicket ticket) {
        stringRedisTemplate.opsForValue().set(formatKey(state),
                JsonUtils.toJsonString(ticket), EXPIRE_MINUTES, TimeUnit.MINUTES);
    }

    public OidcStateTicket get(String state) {
        String json = stringRedisTemplate.opsForValue().get(formatKey(state));
        return JsonUtils.parseObject(json, OidcStateTicket.class);
    }

    public void delete(String state) {
        stringRedisTemplate.delete(formatKey(state));
    }

    private String formatKey(String state) {
        return String.format(AUTH_DATAEASE_OIDC_STATE, state);
    }

    public static class OidcStateTicket {
        private String state;
        private String nonce;
        private String redirectUri;
        private String target;

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getNonce() {
            return nonce;
        }

        public void setNonce(String nonce) {
            this.nonce = nonce;
        }

        public String getRedirectUri() {
            return redirectUri;
        }

        public void setRedirectUri(String redirectUri) {
            this.redirectUri = redirectUri;
        }

        public String getTarget() {
            return target;
        }

        public void setTarget(String target) {
            this.target = target;
        }
    }
}
