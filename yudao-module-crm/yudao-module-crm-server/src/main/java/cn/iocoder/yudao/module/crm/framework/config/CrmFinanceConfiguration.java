package cn.iocoder.yudao.module.crm.framework.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(CrmFinanceReceiptProperties.class)
public class CrmFinanceConfiguration {
}
