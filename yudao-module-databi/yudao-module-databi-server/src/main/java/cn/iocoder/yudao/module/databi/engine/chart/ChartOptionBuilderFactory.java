package cn.iocoder.yudao.module.databi.engine.chart;

import cn.iocoder.yudao.module.databi.engine.chart.impl.*;
import cn.iocoder.yudao.module.databi.enums.ChartTypeEnum;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 图表 Option 构建器工厂
 * <p>
 * 维护 chartType → ChartOptionBuilder 的注册表，
 * 对未实现专用构建器的图表类型使用 {@link GenericChartBuilder} 兜底
 */
@Component
@Slf4j
public class ChartOptionBuilderFactory {

    private final Map<String, ChartOptionBuilder> builders = new ConcurrentHashMap<>();

    /**
     * 所有已由 GenericChartBuilder 兜底的图表类型
     */
    private static final Set<String> GENERIC_CHART_TYPES = Set.of(
            "stacked_bar", "stacked_column", "stacked_line", "stacked_area",
            "percent_bar", "percent_area", "dual_axis",
            "doughnut", "bubble", "sunburst", "sankey", "heatmap",
            "waterfall", "boxplot", "province_map", "custom_geo_map", "flow_map",
            "kline", "bullet", "nightingale_rose", "symmetric_bar", "quadrant",
            "interval_bar", "circle_fill", "indicator_trend", "liquid_fill",
            "pictorial_bar", "parallel_coord", "progress_bar", "rich_text"
    );

    @PostConstruct
    void init() {
        // 注册专用构建器
        register(new BarChartBuilder());
        register(new LineChartBuilder());
        register(new PieChartBuilder());
        register(new ColumnChartBuilder());
        register(new AreaChartBuilder());
        register(new ScatterChartBuilder());
        register(new RadarChartBuilder());
        register(new FunnelChartBuilder());
        register(new GaugeChartBuilder());
        register(new MetricCardBuilder());
        register(new DetailTableBuilder());
        register(new PivotTableBuilder());
        register(new MapChartBuilder());
        register(new TreemapChartBuilder());
        register(new WordcloudChartBuilder());

        // 注册 GenericChartBuilder 兜底
        for (String type : GENERIC_CHART_TYPES) {
            if (!builders.containsKey(type)) {
                register(new GenericChartBuilder(type));
            }
        }

        log.info("[DataBI] 图表构建器工厂初始化完成, 已注册 {} 种图表类型", builders.size());
    }

    /**
     * 注册图表构建器
     *
     * @param builder 构建器实例
     */
    public void register(ChartOptionBuilder builder) {
        builders.put(builder.chartType(), builder);
    }

    /**
     * 获取图表构建器
     *
     * @param chartType 图表类型
     * @return 构建器实例
     * @throws IllegalArgumentException 如果找不到对应的构建器
     */
    public ChartOptionBuilder getBuilder(String chartType) {
        if (chartType == null || chartType.isBlank()) {
            throw new IllegalArgumentException("图表类型不能为空");
        }
        ChartOptionBuilder builder = builders.get(chartType);
        if (builder == null) {
            throw new IllegalArgumentException("不支持的图表类型: " + chartType
                    + ", 可选类型: " + builders.keySet());
        }
        return builder;
    }

    /**
     * 判断是否支持指定图表类型
     *
     * @param chartType 图表类型
     * @return 是否支持
     */
    public boolean supports(String chartType) {
        return chartType != null && builders.containsKey(chartType);
    }

}
