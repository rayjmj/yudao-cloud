package cn.iocoder.yudao.module.report.framework.security.config;

import cn.iocoder.yudao.framework.security.config.AuthorizeRequestsCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

/**
 * Report 模块的 Security 配置
 */
@Configuration("reportSecurityConfiguration")
public class SecurityConfiguration {

    @Bean("reportAuthorizeRequestsCustomizer")
    public AuthorizeRequestsCustomizer authorizeRequestsCustomizer() {
        return new AuthorizeRequestsCustomizer() {

            @Override
            public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
                // Swagger 接口文档
                registry.requestMatchers("/v3/api-docs/**").permitAll()
                        .requestMatchers("/webjars/**").permitAll()
                        .requestMatchers("/swagger-ui").permitAll()
                        .requestMatchers("/swagger-ui/**").permitAll();
                // Spring Boot Actuator 的安全配置
                registry.requestMatchers("/actuator").permitAll()
                        .requestMatchers("/actuator/**").permitAll();
                // Druid 监控
                registry.requestMatchers("/druid/**").permitAll();
                // 积木报表
                registry.requestMatchers("/jmreport/**").permitAll();
                // 积木仪表盘
                registry.requestMatchers("/drag/**").permitAll();
                registry.requestMatchers("/jimubi/**").permitAll();
                // luck-report 导出端点（PDF/Word/Excel 通过 window.open 下载，无法携带 Authorization header）
                // 图片、资源文件也通过 <img src> 直接加载，同理
                registry.requestMatchers("/report/pdf/**").permitAll()
                        .requestMatchers("/report/word/**").permitAll()
                        .requestMatchers("/report/excel/**").permitAll()
                        .requestMatchers("/report/excel97/**").permitAll()
                        .requestMatchers("/report/image/**").permitAll()
                        .requestMatchers("/report/chart/**").permitAll()
                        .requestMatchers("/report/res/**").permitAll()
                        .requestMatchers("/report/html/**").permitAll();
            }

        };
    }

}
