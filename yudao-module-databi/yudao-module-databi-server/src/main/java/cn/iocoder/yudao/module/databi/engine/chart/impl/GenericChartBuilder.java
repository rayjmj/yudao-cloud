package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用图表构建器
 * <p>
 * 对未实现专用构建器的图表类型，生成基础的 ECharts option。
 * 根据 chartType 映射到合适的 ECharts series type，
 * 适用于: stacked_bar, stacked_column, stacked_line, stacked_area,
 * percent_bar, percent_area, dual_axis, doughnut, bubble, sunburst,
 * sankey, heatmap, waterfall, boxplot, province_map, custom_geo_map,
 * flow_map, kline, bullet, nightingale_rose, symmetric_bar, quadrant,
 * interval_bar, circle_fill, indicator_trend, liquid_fill, pictorial_bar,
 * parallel_coord, progress_bar, rich_text 等
 */
public class GenericChartBuilder extends ChartOptionBuilder {

    private final String type;

    public GenericChartBuilder(String type) {
        this.type = type;
    }

    @Override
    public String chartType() {
        return type;
    }

    @Override
    public Map<String, Object> buildOption(List<Map<String, Object>> data,
                                           List<Map<String, Object>> dimensions,
                                           List<Map<String, Object>> metrics,
                                           Map<String, Object> styleConfig,
                                           Map<String, Object> customOption) {
        Map<String, Object> option = new LinkedHashMap<>();

        // 通用 tooltip
        option.put("tooltip", buildTooltip(styleConfig));
        option.put("legend", buildLegend(styleConfig));

        // 解析 ECharts series type
        String echartsType = resolveEchartsType(type);

        // 维度
        String dimField = null;
        if (dimensions != null && !dimensions.isEmpty()) {
            dimField = getDimensionFieldName(dimensions.get(0));
        }
        List<Object> categoryData = extractDimensionValues(data, dimField);

        // 根据系列类型决定是否需要坐标轴
        boolean needAxis = isAxisChart(echartsType);

        if (needAxis) {
            option.put("grid", buildGrid(styleConfig));

            boolean isHorizontal = isHorizontalChart(type);

            if (isHorizontal) {
                // 水平条形图：yAxis=category, xAxis=value
                Map<String, Object> yAxis = new LinkedHashMap<>();
                yAxis.put("type", "category");
                yAxis.put("data", categoryData);
                option.put("yAxis", yAxis);

                Map<String, Object> xAxis = new LinkedHashMap<>();
                xAxis.put("type", "value");
                option.put("xAxis", xAxis);
            } else {
                // 垂直图表：xAxis=category, yAxis=value
                Map<String, Object> xAxis = new LinkedHashMap<>();
                xAxis.put("type", "category");
                xAxis.put("data", categoryData);
                option.put("xAxis", xAxis);

                Map<String, Object> yAxis = new LinkedHashMap<>();
                yAxis.put("type", "value");
                option.put("yAxis", yAxis);
            }
        }

        // series
        List<Map<String, Object>> seriesList = new ArrayList<>();
        boolean isStacked = type.contains("stacked") || type.contains("percent");

        if (metrics != null) {
            for (int i = 0; i < metrics.size(); i++) {
                Map<String, Object> metric = metrics.get(i);
                String metricField = getMetricFieldName(metric);
                String displayName = getMetricDisplayName(metric);

                Map<String, Object> series = new LinkedHashMap<>();
                series.put("name", displayName);
                series.put("type", echartsType);
                series.put("data", buildSeriesData(data, dimField, metricField, echartsType));

                // 堆叠配置
                if (isStacked) {
                    series.put("stack", "total");
                }

                // 面积图填充
                if (type.contains("area")) {
                    Map<String, Object> areaStyle = new LinkedHashMap<>();
                    areaStyle.put("opacity", 0.3);
                    series.put("areaStyle", areaStyle);
                }

                // 百分比堆叠
                if (type.contains("percent")) {
                    series.put("stack", "total");
                    // 前端需要处理百分比计算
                }

                // 环形图
                if ("doughnut".equals(type)) {
                    series.put("radius", List.of("40%", "70%"));
                    series.put("center", List.of("50%", "50%"));
                }

                // 南丁格尔玫瑰图
                if ("nightingale_rose".equals(type)) {
                    series.put("roseType", "area");
                    series.put("radius", List.of("10%", "70%"));
                }

                // 双轴图：第二个指标放到第二个 yAxis
                if ("dual_axis".equals(type) && i == 1) {
                    series.put("yAxisIndex", 1);
                }

                seriesList.add(series);
            }
        }

        // 双轴图：增加第二个 yAxis
        if ("dual_axis".equals(type) && metrics != null && metrics.size() > 1) {
            Map<String, Object> yAxis2 = new LinkedHashMap<>();
            yAxis2.put("type", "value");
            yAxis2.put("name", getMetricDisplayName(metrics.get(1)));

            Object existingYAxis = option.get("yAxis");
            if (existingYAxis instanceof Map) {
                option.put("yAxis", List.of(existingYAxis, yAxis2));
            }
        }

        option.put("series", seriesList);

        // 颜色
        List<String> colors = getStyleStringList(styleConfig, "colors");
        if (colors != null && !colors.isEmpty()) {
            option.put("color", colors);
        }

        return applyCustomOption(option, customOption);
    }

    /**
     * 将 DataBI 图表类型映射到 ECharts series type
     */
    private String resolveEchartsType(String dataBiType) {
        return switch (dataBiType) {
            case "stacked_bar", "percent_bar", "symmetric_bar", "interval_bar" -> "bar";
            case "stacked_column" -> "bar";
            case "stacked_line" -> "line";
            case "stacked_area", "percent_area", "indicator_trend" -> "line";
            case "dual_axis" -> "bar"; // 第一系列用 bar
            case "doughnut", "nightingale_rose" -> "pie";
            case "bubble", "quadrant" -> "scatter";
            case "sunburst" -> "sunburst";
            case "sankey" -> "sankey";
            case "heatmap" -> "heatmap";
            case "waterfall" -> "bar";
            case "boxplot" -> "boxplot";
            case "kline" -> "candlestick";
            case "bullet" -> "bar";
            case "circle_fill", "liquid_fill" -> "liquidFill";
            case "pictorial_bar" -> "pictorialBar";
            case "parallel_coord" -> "parallel";
            case "progress_bar" -> "bar";
            case "province_map", "custom_geo_map", "flow_map" -> "map";
            case "rich_text" -> "custom";
            default -> "bar";
        };
    }

    /**
     * 判断是否为需要坐标轴的图表类型
     */
    private boolean isAxisChart(String echartsType) {
        return switch (echartsType) {
            case "bar", "line", "scatter", "candlestick", "boxplot", "heatmap", "pictorialBar" -> true;
            default -> false;
        };
    }

    /**
     * 判断是否为水平方向的图表
     */
    private boolean isHorizontalChart(String dataBiType) {
        return switch (dataBiType) {
            case "stacked_column", "symmetric_bar", "interval_bar", "bullet", "progress_bar" -> true;
            default -> false;
        };
    }

    /**
     * 构建系列数据
     */
    private Object buildSeriesData(List<Map<String, Object>> data, String dimField,
                                   String metricField, String echartsType) {
        if (data == null || data.isEmpty()) {
            return new ArrayList<>();
        }

        // 饼图/环形图/旭日图需要 [{name, value}] 格式
        if ("pie".equals(echartsType) || "sunburst".equals(echartsType)) {
            List<Map<String, Object>> pieData = new ArrayList<>();
            for (Map<String, Object> row : data) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", dimField != null ? String.valueOf(row.getOrDefault(dimField, "")) : "");
                item.put("value", metricField != null ? row.getOrDefault(metricField, 0) : 0);
                pieData.add(item);
            }
            return pieData;
        }

        // 普通数值数组
        return extractMetricValues(data, metricField);
    }

}
