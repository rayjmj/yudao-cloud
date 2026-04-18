package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 饼图构建器
 * <p>
 * 无坐标轴，series: [{type:'pie', data:[{name, value}...]}]
 */
public class PieChartBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "pie";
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
        tooltip.put("formatter", "{a} <br/>{b}: {c} ({d}%)");
        option.put("tooltip", tooltip);

        // legend
        option.put("legend", buildLegend(styleConfig));

        // series
        String dimField = null;
        if (dimensions != null && !dimensions.isEmpty()) {
            dimField = getDimensionFieldName(dimensions.get(0));
        }
        String metricField = null;
        if (metrics != null && !metrics.isEmpty()) {
            metricField = getMetricFieldName(metrics.get(0));
        }

        // 构建 pie data: [{name, value}, ...]
        List<Map<String, Object>> pieData = new ArrayList<>();
        if (data != null && dimField != null && metricField != null) {
            for (Map<String, Object> row : data) {
                Map<String, Object> item = new LinkedHashMap<>();
                Object name = row.get(dimField);
                Object value = row.get(metricField);
                item.put("name", name != null ? name.toString() : "");
                item.put("value", value != null ? value : 0);
                pieData.add(item);
            }
        }

        Map<String, Object> series = new LinkedHashMap<>();
        series.put("name", metricField != null ? metricField : "");
        series.put("type", "pie");
        series.put("data", pieData);

        // 半径
        String radius = getStyleString(styleConfig, "radius", "55%");
        series.put("radius", radius);

        // 中心
        List<String> center = getStyleStringList(styleConfig, "center");
        if (center != null && center.size() == 2) {
            series.put("center", center);
        } else {
            series.put("center", List.of("50%", "50%"));
        }

        // 标签
        Map<String, Object> label = new LinkedHashMap<>();
        boolean labelShow = getStyleBoolean(styleConfig, "labelShow", true);
        label.put("show", labelShow);
        String labelPosition = getStyleString(styleConfig, "labelPosition", "outside");
        label.put("position", labelPosition);
        if ("outside".equals(labelPosition)) {
            label.put("formatter", "{b}: {d}%");
        }
        series.put("label", label);

        // 强调
        Map<String, Object> emphasis = new LinkedHashMap<>();
        Map<String, Object> emphasisItemStyle = new LinkedHashMap<>();
        emphasisItemStyle.put("shadowBlur", 10);
        emphasisItemStyle.put("shadowOffsetX", 0);
        emphasisItemStyle.put("shadowColor", "rgba(0, 0, 0, 0.5)");
        emphasis.put("itemStyle", emphasisItemStyle);
        series.put("emphasis", emphasis);

        option.put("series", List.of(series));

        // 颜色
        List<String> colors = getStyleStringList(styleConfig, "colors");
        if (colors != null && !colors.isEmpty()) {
            option.put("color", colors);
        }

        return applyCustomOption(option, customOption);
    }

}
