package cn.iocoder.yudao.module.system.framework.speech.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 讯飞语音识别配置类
 *
 * @author yudao
 */
@Configuration
@EnableConfigurationProperties(XfyunProperties.class)
@ConditionalOnProperty(prefix = "yudao.xfyun", name = "enabled", havingValue = "true")
public class XfyunConfiguration {
}
