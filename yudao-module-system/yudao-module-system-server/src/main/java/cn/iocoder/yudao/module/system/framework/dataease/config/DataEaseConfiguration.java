package cn.iocoder.yudao.module.system.framework.dataease.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.Collections;

/**
 * DataEase 集成配置类
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(DataEaseProperties.class)
public class DataEaseConfiguration {

    /**
     * 提供默认 RestTemplate，避免系统内按类型注入时出现多个候选冲突。
     * 保持与框架自动配置一致：@LoadBalanced + @Primary。
     */
    @Bean
    @Primary
    @LoadBalanced
    public RestTemplate primaryRestTemplate(RestTemplateBuilder restTemplateBuilder) {
        return restTemplateBuilder.build();
    }

    /** DataEase 请求超时（毫秒），避免 DataEase 不可达时后端无限挂起导致前端 30s 超时 */
    private static final int CONNECT_TIMEOUT_MS = 8000;
    private static final int READ_TIMEOUT_MS = 15000;

    /**
     * DataEase 专用 RestTemplate。使用 BufferingClientHttpRequestFactory 确保发送 Content-Length
     * 而非 Transfer-Encoding: chunked，避免 APISIX/openresty 返回 400 Bad Request。
     * 同时设置连接/读取超时，DataEase 不可达时快速失败并返回明确错误（而非前端 30s 超时）。
     */
    @Bean
    public RestTemplate dataEaseRestTemplate() {
        SimpleClientHttpRequestFactory simple = new SimpleClientHttpRequestFactory();
        simple.setConnectTimeout(CONNECT_TIMEOUT_MS);
        simple.setReadTimeout(READ_TIMEOUT_MS);
        simple.setBufferRequestBody(true);
        BufferingClientHttpRequestFactory buffering = new BufferingClientHttpRequestFactory(simple);
        RestTemplate rest = new RestTemplate(buffering);
        rest.setInterceptors(Collections.singletonList(new ClientHttpRequestInterceptor() {
            @Override
            public ClientHttpResponse intercept(HttpRequest request, byte[] body,
                                                ClientHttpRequestExecution execution) throws IOException {
                request.getHeaders().set("User-Agent", "DataEase-Client/1.0");
                return execution.execute(request, body);
            }
        }));
        return rest;
    }
}
