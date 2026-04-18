package cn.iocoder.yudao.module.databi.framework.rpc.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration(value = "databiRpcConfiguration", proxyBeanMethods = false)
@EnableFeignClients() // 后续按需添加 Feign 客户端类
public class RpcConfiguration {
}
