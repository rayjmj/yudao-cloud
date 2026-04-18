package com.luck.report.web.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * luck-report 主配置类
 * 通过 @Import(LuckReportMainConfig.class) 集成时，
 * 需要 @ComponentScan 扫描控制器和核心 Bean，否则 @Controller 不会被注册到 Spring MVC
 */
@Configuration
@ComponentScan({
        "com.luck.report.web",   // 扫描控制器、Filter、异常处理器
        "com.luck.report.core"   // 扫描报表引擎核心 Bean
})
@Import({
        LuckReportConsoleConfig.class,
        WebConfig.class
})
public class LuckReportMainConfig {
}
