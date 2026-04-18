package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 折线图构建器
 * <p>
 * xAxis: category
 * yAxis: value
 * series: [{type:'line', data:[...], smooth: configurable}]
 */
public class LineChartBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "line";
    }

    @Override
    public Map<String, Object> buildOption(List<Map<String, Object>> data,
                                           List<Map<String, Object>> dimensions,
                                           List<Map<String, Object>> metrics,
                                           Map<String, Object> styleConfig,
                                           Map<String, Object> customOption) {
        Map<String, Object> option = new LinkedHashMap<>();

        option.put("tooltip", buildTooltip(styleConfig));
        option.put("legend", buildLegend(styleConfig));
        option.put("grid", buildGrid(styleConfig));

        // 维度 → xAxis
        String dimField = null;
        if (dimensions != null && !dimensions.isEmpty()) {
            dimField = getDimensionFieldName(dimensions.get(0));
        }

        List<Object> categoryData = extractDimensionValues(data, dimField);

        Map<String, Object> xAxis = new LinkedHashMap<>();
        xAxis.put("type", "category");
        xAxis.put("data", categoryData);
        xAxis.put("boundaryGap", false);
        option.put("xAxis", xAxis);

        Map<String, Object> yAxis = new LinkedHashMap<>();
        yAxis.put("type", "value");
        option.put("yAxis", yAxis);

        // series
        boolean smooth = getStyleBoolean(styleConfig, "smooth", false);
        boolean showSymbol = getStyleBoolean(styleConfig, "showSymbol", true);

        List<Map<String, Object>> seriesList = new ArrayList<>();
        if (metrics != null) {
            for (Map<String, Object> metric : metrics) {
                String metricField = getMetricFieldName(metric);
                String displayName = getMetricDisplayName(metric);

                Map<String, Object> series = new LinkedHashMap<>();
                series.put("name", displayName);
                series.put("type", "line");
                series.put("data", extractMetricValues(data, metricField));
                series.put("smooth", smooth);
                series.put("showSymbol", showSymbol);

                if (getStyleBoolean(styleConfig, "labelShow", false)) {
                    Map<String, Object> label = new LinkedHashMap<>();
                    label.put("show", true);
                    label.put("position", "top");
                    series.put("label", label);
                }

                seriesList.add(series);
            }
        }
        option.put("series", seriesList);

        List<String> colors = getStyleStringList(styleConfig, "colors");
        if (colors != null && !colors.isEmpty()) {
            option.put("color", colors);
        }

        return applyCustomOption(option, customOption);
    }

}
