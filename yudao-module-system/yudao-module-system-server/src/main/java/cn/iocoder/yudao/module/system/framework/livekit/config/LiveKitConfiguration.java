package cn.iocoder.yudao.module.system.framework.livekit.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * LiveKit 自动配置
 *
 * <p>仅负责绑定 {@link LiveKitProperties}，实际启用逻辑由调用方根据 {@code enabled} 字段判断。</p>
 *
 * @author yudao
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(LiveKitProperties.class)
public class LiveKitConfiguration {
}

