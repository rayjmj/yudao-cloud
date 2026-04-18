package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 漏斗图构建器
 * <p>
 * series: [{type:'funnel', data:[{name, value}...], sort:'descending'}]
 */
public class FunnelChartBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "funnel";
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
        tooltip.put("formatter", "{a} <br/>{b}: {c}");
        option.put("tooltip", tooltip);

        option.put("legend", buildLegend(styleConfig));

        // 维度和指标
        String dimField = null;
        if (dimensions != null && !dimensions.isEmpty()) {
            dimField = getDimensionFieldName(dimensions.get(0));
        }
        String metricField = null;
        if (metrics != null && !metrics.isEmpty()) {
            metricField = getMetricFieldName(metrics.get(0));
        }

        // 构建 funnel data
        List<Map<String, Object>> funnelData = new ArrayList<>();
        if (data != null && dimField != null && metricField != null) {
            for (Map<String, Object> row : data) {
                Map<String, Object> item = new LinkedHashMap<>();
                Object name = row.get(dimField);
                Object value = row.get(metricField);
                item.put("name", name != null ? name.toString() : "");
                item.put("value", value != null ? value : 0);
                funnelData.add(item);
            }
        }

        Map<String, Object> series = new LinkedHashMap<>();
        series.put("name", metricField != null ? metricField : "funnel");
        series.put("type", "funnel");
        series.put("data", funnelData);
        series.put("sort", getStyleString(styleConfig, "funnelSort", "descending"));
        series.put("left", "10%");
        series.put("top", "60");
        series.put("bottom", "60");
        series.put("width", "80%");
        series.put("min", 0);
        series.put("minSize", "0%");
        series.put("maxSize", "100%");
        series.put("gap", getStyleNumber(styleConfig, "funnelGap", 2));

        // 标签
        Map<String, Object> label = new LinkedHashMap<>();
        label.put("show", true);
        label.put("position", getStyleString(styleConfig, "labelPosition", "inside"));
        series.put("label", label);

        // 强调
        Map<String, Object> emphasis = new LinkedHashMap<>();
        Map<String, Object> emphasisLabel = new LinkedHashMap<>();
        emphasisLabel.put("fontSize", 16);
        emphasis.put("label", emphasisLabel);
        series.put("emphasis", emphasis);

        option.put("series", List.of(series));

        List<String> colors = getStyleStringList(styleConfig, "colors");
        if (colors != null && !colors.isEmpty()) {
            option.put("color", colors);
        }

        return applyCustomOption(option, customOption);
    }

}
