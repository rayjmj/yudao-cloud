package cn.iocoder.yudao.module.system.framework.push.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * App 推送配置（Expo + 阿里云）
 *
 * @author Itabashi
 */
@Configuration
@EnableConfigurationProperties({PushAliyunProperties.class, PushHuaweiProperties.class})
public class PushConfiguration {
}
