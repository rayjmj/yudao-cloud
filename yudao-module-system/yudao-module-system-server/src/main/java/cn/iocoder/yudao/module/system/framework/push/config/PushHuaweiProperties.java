package cn.iocoder.yudao.module.system.framework.push.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 华为 Push Kit 配置（鸿蒙端推送）
 * <p>
 * 在 AppGallery Connect 创建应用后，从「项目设置」-「应用」获取 client_id、client_secret、app_id
 * </p>
 *
 * @author Itabashi
 */
@ConfigurationProperties(prefix = "yudao.push.huawei")
@Data
public class PushHuaweiProperties {

    /**
     * 是否启用华为推送（未配置或未启用时 harmony 平台不发送）
     */
    private Boolean enabled = false;
    /**
     * OAuth2 client_id（应用凭证）
     */
    private String clientId = "";
    /**
     * OAuth2 client_secret（应用凭证）
     */
    private String clientSecret = "";
    /**
     * 应用 ID（Application ID，用于推送 API 路径）
     */
    private String appId = "";
}
