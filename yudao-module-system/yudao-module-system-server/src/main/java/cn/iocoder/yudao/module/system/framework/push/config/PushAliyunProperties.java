package cn.iocoder.yudao.module.system.framework.push.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 阿里云移动推送配置（Android 端）
 *
 * @author Itabashi
 */
@ConfigurationProperties(prefix = "yudao.push.aliyun")
@Data
public class PushAliyunProperties {

    /**
     * 是否启用阿里云推送（未配置或未启用时 Android 不发送）
     */
    private Boolean enabled = false;
    /**
     * 控制台应用 AppKey
     */
    private Long appKey = 0L;
    /**
     * 阿里云 AccessKeyId
     */
    private String accessKeyId = "";
    /**
     * 阿里云 AccessKeySecret
     */
    private String accessKeySecret = "";
    /**
     * 地域，默认杭州
     */
    private String regionId = "cn-hangzhou";
}
