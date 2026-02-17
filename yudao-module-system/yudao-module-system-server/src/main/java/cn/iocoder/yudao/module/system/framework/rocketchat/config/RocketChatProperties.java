package cn.iocoder.yudao.module.system.framework.rocketchat.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Rocket.Chat 配置属性
 *
 * @author yudao
 */
@ConfigurationProperties(prefix = "yudao.rocket-chat")
@Validated
@Data
public class RocketChatProperties {

    /**
     * 是否启用 Rocket.Chat 集成
     */
    private Boolean enabled = false;
    /**
     * Rocket.Chat 服务根地址，如 https://chat.example.com（勿以 / 结尾）
     */
    private String serverUrl = "";
    /**
     * RC 管理员账号（用于创建用户、创建 Token）
     */
    private String adminUsername = "";
    /**
     * RC 管理员密码
     */
    private String adminPassword = "";
    /**
     * 派生 RC 用户密码的密钥（与 userId 组合生成唯一密码，不落库）
     */
    private String userPasswordSecret = "yudao-rc-secret";
}
