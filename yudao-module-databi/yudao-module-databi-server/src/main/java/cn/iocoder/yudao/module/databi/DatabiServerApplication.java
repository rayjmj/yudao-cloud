package cn.iocoder.yudao.module.databi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * DataBI 模块 — 自建数据可视化 BI 平台
 *
 * 提供数据源管理、数据集、图表设计、仪表盘、数据大屏、模板市场、
 * 定时报告、数据填报、告警监控、血缘分析等完整 BI 能力。
 */
@SpringBootApplication
public class DatabiServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DatabiServerApplication.class, args);
    }

}
