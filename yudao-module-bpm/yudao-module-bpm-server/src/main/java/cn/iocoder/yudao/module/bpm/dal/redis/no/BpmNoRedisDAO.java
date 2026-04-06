package cn.iocoder.yudao.module.bpm.dal.redis.no;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.iocoder.yudao.module.bpm.dal.redis.RedisKeyConstants;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * BPM OA 单号序号的 Redis DAO
 */
@Repository
public class BpmNoRedisDAO {

    /**
     * 费用报销
     */
    public static final String EXPENSE_NO_PREFIX = "BX";

    /**
     * 付款申请
     */
    public static final String PAYMENT_REQUEST_NO_PREFIX = "FK";

    /**
     * 用印申请
     */
    public static final String SEAL_NO_PREFIX = "YS";

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 生成序号，使用当前日期，格式为 {PREFIX} + yyyyMMdd + 6 位自增
     * 例如说：BX 20260406 000001（没有中间空格）
     *
     * @param prefix 前缀
     * @return 序号
     */
    public String generate(String prefix) {
        // 递增序号
        String noPrefix = prefix + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN);
        String key = RedisKeyConstants.OA_SEQ_NO + noPrefix;
        Long no = stringRedisTemplate.opsForValue().increment(key);
        // 设置过期时间
        stringRedisTemplate.expire(key, Duration.ofDays(1L));
        return noPrefix + String.format("%06d", no);
    }

}
