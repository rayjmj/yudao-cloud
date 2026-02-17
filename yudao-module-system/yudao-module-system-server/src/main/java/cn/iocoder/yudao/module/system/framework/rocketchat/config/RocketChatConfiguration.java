package cn.iocoder.yudao.module.system.framework.rocketchat.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Rocket.Chat 配置类
 *
 * @author yudao
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(RocketChatProperties.class)
public class RocketChatConfiguration {

    @Bean
    public RestTemplate rocketChatRestTemplate() {
        return new RestTemplate();
    }
}
