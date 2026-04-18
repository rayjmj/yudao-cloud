package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 散点图构建器
 * <p>
 * 至少需要两个指标（x轴值和y轴值），维度用于分组
 */
public class ScatterChartBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "scatter";
    }

    @Override
    public Map<String, Object> buildOption(List<Map<String, Object>> data,
                                           List<Map<String, Object>> dimensions,
                                           List<Map<String, Object>> metrics,
                                           Map<String, Object> styleConfig,
                                           Map<String, Object> customOption) {
        Map<String, Object> option = new LinkedHashMap<>();

        // tooltip
        Map<String, Object> tooltip = new LinkedHashMap<>();
        tooltip.put("trigger", "item");
        option.put("tooltip", tooltip);

        option.put("legend", buildLegend(styleConfig));
        option.put("grid", buildGrid(styleConfig));

        // xAxis
        Map<String, Object> xAxis = new LinkedHashMap<>();
        xAxis.put("type", "value");
        String xAxisName = null;
        if (metrics != null && !metrics.isEmpty()) {
            xAxisName = getMetricDisplayName(metrics.get(0));
            xAxis.put("name", xAxisName);
        }
        option.put("xAxis", xAxis);

        // yAxis
        Map<String, Object> yAxis = new LinkedHashMap<>();
        yAxis.put("type", "value");
        if (metrics != null && metrics.size() > 1) {
            yAxis.put("name", getMetricDisplayName(metrics.get(1)));
        }
        option.put("yAxis", yAxis);

        // series
        // 如果有维度字段，按维度分组生成多个系列；否则生成单个系列
        String dimField = null;
        if (dimensions != null && !dimensions.isEmpty()) {
            dimField = getDimensionFieldName(dimensions.get(0));
        }

        String xField = (metrics != null && !metrics.isEmpty()) ? getMetricFieldName(metrics.get(0)) : null;
        String yField = (metrics != null && metrics.size() > 1) ? getMetricFieldName(metrics.get(1)) : xField;

        List<Map<String, Object>> seriesList = new ArrayList<>();

        if (dimField != null && data != null) {
            // 按维度分组
            Map<String, List<List<Object>>> groupedData = new LinkedHashMap<>();
            for (Map<String, Object> row : data) {
                String group = String.valueOf(row.getOrDefault(dimField, ""));
                groupedData.computeIfAbsent(group, k -> new ArrayList<>());

                List<Object> point = new ArrayList<>();
                point.add(row.getOrDefault(xField, 0));
                point.add(row.getOrDefault(yField, 0));
                groupedData.get(group).add(point);
            }

            for (Map.Entry<String, List<List<Object>>> entry : groupedData.entrySet()) {
                Map<String, Object> series = new LinkedHashMap<>();
                series.put("name", entry.getKey());
                series.put("type", "scatter");
                series.put("data", entry.getValue());
                Number symbolSize = getStyleNumber(styleConfig, "symbolSize", 10);
                series.put("symbolSize", symbolSize);
                seriesList.add(series);
            }
        } else if (data != null) {
            // 无维度，单个系列
            List<List<Object>> scatterData = new ArrayList<>();
            for (Map<String, Object> row : data) {
                List<Object> point = new ArrayList<>();
                point.add(row.getOrDefault(xField, 0));
                point.add(row.getOrDefault(yField, 0));
                scatterData.add(point);
            }

            Map<String, Object> series = new LinkedHashMap<>();
            series.put("name", "scatter");
            series.put("type", "scatter");
            series.put("data", scatterData);
            series.put("symbolSize", getStyleNumber(styleConfig, "symbolSize", 10));
            seriesList.add(series);
        }

        option.put("series", seriesList);

        List<String> colors = getStyleStringList(styleConfig, "colors");
        if (colors != null && !colors.isEmpty()) {
            option.put("color", colors);
        }

        return applyCustomOption(option, customOption);
    }

}
