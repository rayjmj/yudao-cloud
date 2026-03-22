package cn.iocoder.yudao.module.system.dal.redis.oauth2;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.system.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.system.dal.redis.RedisKeyConstants.OAUTH2_ACCESS_TOKEN;
import static cn.iocoder.yudao.module.system.dal.redis.RedisKeyConstants.OAUTH2_KICKED_TOKEN;
import static cn.iocoder.yudao.module.system.dal.redis.RedisKeyConstants.OAUTH2_LATEST_DEVICE;

/**
 * {@link OAuth2AccessTokenDO} 的 RedisDAO
 *
 */
@Repository
public class OAuth2AccessTokenRedisDAO {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public OAuth2AccessTokenDO get(String accessToken) {
        String redisKey = formatKey(accessToken);
        return JsonUtils.parseObject(stringRedisTemplate.opsForValue().get(redisKey), OAuth2AccessTokenDO.class);
    }

    public void set(OAuth2AccessTokenDO accessTokenDO) {
        String redisKey = formatKey(accessTokenDO.getAccessToken());
        // 清理多余字段，避免缓存
        accessTokenDO.setUpdater(null).setUpdateTime(null).setCreateTime(null).setCreator(null).setDeleted(null);
        long time = LocalDateTimeUtil.between(LocalDateTime.now(), accessTokenDO.getExpiresTime(), ChronoUnit.SECONDS);
        if (time > 0) {
            stringRedisTemplate.opsForValue().set(redisKey, JsonUtils.toJsonString(accessTokenDO), time, TimeUnit.SECONDS);
        }
    }

    public void delete(String accessToken) {
        String redisKey = formatKey(accessToken);
        stringRedisTemplate.delete(redisKey);
    }

    public void deleteList(Collection<String> accessTokens) {
        List<String> redisKeys = CollectionUtils.convertList(accessTokens, OAuth2AccessTokenRedisDAO::formatKey);
        stringRedisTemplate.delete(redisKeys);
    }

    /**
     * 标记 token 为"被踢出"（单设备登录），TTL 5 分钟
     */
    public void markKicked(String accessToken) {
        String redisKey = String.format(OAUTH2_KICKED_TOKEN, accessToken);
        stringRedisTemplate.opsForValue().set(redisKey, "1", 5, TimeUnit.MINUTES);
    }

    /**
     * 检查 token 是否曾被踢出
     */
    public boolean isKicked(String accessToken) {
        String redisKey = String.format(OAUTH2_KICKED_TOKEN, accessToken);
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(redisKey));
    }

    /**
     * 记录用户最新登录的 deviceId（单设备登录）
     */
    public void setLatestDevice(Long userId, Integer userType, String deviceId) {
        String redisKey = String.format(OAUTH2_LATEST_DEVICE, userType, userId);
        stringRedisTemplate.opsForValue().set(redisKey, deviceId);
    }

    /**
     * 获取用户最新登录的 deviceId
     */
    public String getLatestDevice(Long userId, Integer userType) {
        String redisKey = String.format(OAUTH2_LATEST_DEVICE, userType, userId);
        return stringRedisTemplate.opsForValue().get(redisKey);
    }

    private static String formatKey(String accessToken) {
        return String.format(OAUTH2_ACCESS_TOKEN, accessToken);
    }

}
