package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 柱状图构建器（垂直柱状图）
 * <p>
 * xAxis: category (维度值)
 * yAxis: value
 * series: [{type:'bar', data:[...]}]
 */
public class BarChartBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "bar";
    }

    @Override
    public Map<String, Object> buildOption(List<Map<String, Object>> data,
                                           List<Map<String, Object>> dimensions,
                                           List<Map<String, Object>> metrics,
                                           Map<String, Object> styleConfig,
                                           Map<String, Object> customOption) {
        Map<String, Object> option = new LinkedHashMap<>();

        // tooltip
        option.put("tooltip", buildTooltip(styleConfig));

        // legend
        option.put("legend", buildLegend(styleConfig));

        // grid
        option.put("grid", buildGrid(styleConfig));

        // 维度：取第一个维度作为 xAxis
        String dimField = null;
        if (dimensions != null && !dimensions.isEmpty()) {
            dimField = getDimensionFieldName(dimensions.get(0));
        }

        List<Object> categoryData = extractDimensionValues(data, dimField);

        // xAxis
        Map<String, Object> xAxis = new LinkedHashMap<>();
        xAxis.put("type", "category");
        xAxis.put("data", categoryData);
        boolean rotateLabel = getStyleBoolean(styleConfig, "xAxisRotate", false);
        if (rotateLabel) {
            Map<String, Object> axisLabel = new LinkedHashMap<>();
            axisLabel.put("rotate", getStyleNumber(styleConfig, "xAxisRotateAngle", 45));
            xAxis.put("axisLabel", axisLabel);
        }
        option.put("xAxis", xAxis);

        // yAxis
        Map<String, Object> yAxis = new LinkedHashMap<>();
        yAxis.put("type", "value");
        option.put("yAxis", yAxis);

        // series：每个指标一个系列
        List<Map<String, Object>> seriesList = new ArrayList<>();
        if (metrics != null) {
            for (Map<String, Object> metric : metrics) {
                String metricField = getMetricFieldName(metric);
                String displayName = getMetricDisplayName(metric);

                Map<String, Object> series = new LinkedHashMap<>();
                series.put("name", displayName);
                series.put("type", "bar");
                series.put("data", extractMetricValues(data, metricField));

                // 标签
                if (getStyleBoolean(styleConfig, "labelShow", false)) {
                    Map<String, Object> label = new LinkedHashMap<>();
                    label.put("show", true);
                    label.put("position", getStyleString(styleConfig, "labelPosition", "top"));
                    series.put("label", label);
                }

                seriesList.add(series);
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

}
