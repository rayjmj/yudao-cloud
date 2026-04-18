package cn.iocoder.yudao.module.databi.framework.security.config;

import cn.iocoder.yudao.framework.security.config.AuthorizeRequestsCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

/**
 * DataBI 模块的 Security 配置
 */
@Configuration("databiSecurityConfiguration")
public class SecurityConfiguration {

    @Bean("databiAuthorizeRequestsCustomizer")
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
                // DataBI 公开分享页面（免登录访问已分享的仪表盘/大屏）
                registry.requestMatchers("/admin-api/databi/share/public/**").permitAll();
                // DataBI 自定义字体 CSS（公开访问）
                registry.requestMatchers("/admin-api/databi/font/css").permitAll();
                // DataBI 图表类型列表（公开访问）
                registry.requestMatchers("/admin-api/databi/chart/types").permitAll();
            }

        };
    }

}
