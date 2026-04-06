package cn.iocoder.yudao.module.system.framework.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(HrFinanceProperties.class)
public class HrFinanceConfiguration {
}
