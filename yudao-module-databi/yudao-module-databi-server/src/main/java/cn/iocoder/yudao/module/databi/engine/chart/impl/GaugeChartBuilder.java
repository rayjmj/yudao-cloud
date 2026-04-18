package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘构建器
 * <p>
 * 显示单个指标值，series: [{type:'gauge', data:[{value, name}]}]
 */
public class GaugeChartBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "gauge";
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
        tooltip.put("formatter", "{a} <br/>{b}: {c}");
        option.put("tooltip", tooltip);

        // 取第一个指标的第一行数据
        String metricField = null;
        String displayName = "gauge";
        if (metrics != null && !metrics.isEmpty()) {
            metricField = getMetricFieldName(metrics.get(0));
            displayName = getMetricDisplayName(metrics.get(0));
        }

        Object gaugeValue = 0;
        if (data != null && !data.isEmpty() && metricField != null) {
            gaugeValue = data.get(0).getOrDefault(metricField, 0);
        }

        // series
        Map<String, Object> gaugeData = new LinkedHashMap<>();
        gaugeData.put("value", gaugeValue);
        gaugeData.put("name", displayName);

        Map<String, Object> series = new LinkedHashMap<>();
        series.put("name", displayName);
        series.put("type", "gauge");
        series.put("data", List.of(gaugeData));
        series.put("min", getStyleNumber(styleConfig, "gaugeMin", 0));
        series.put("max", getStyleNumber(styleConfig, "gaugeMax", 100));

        // 进度条样式
        if (getStyleBoolean(styleConfig, "gaugeProgress", false)) {
            Map<String, Object> progress = new LinkedHashMap<>();
            progress.put("show", true);
            progress.put("width", getStyleNumber(styleConfig, "gaugeProgressWidth", 18));
            series.put("progress", progress);
        }

        // 刻度
        Map<String, Object> axisTick = new LinkedHashMap<>();
        axisTick.put("show", getStyleBoolean(styleConfig, "gaugeTickShow", true));
        series.put("axisTick", axisTick);

        // 分割线
        Map<String, Object> splitLine = new LinkedHashMap<>();
        splitLine.put("length", getStyleNumber(styleConfig, "gaugeSplitLength", 15));
        series.put("splitLine", splitLine);

        // 标签
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("fontSize", getStyleNumber(styleConfig, "gaugeFontSize", 24));
        detail.put("valueAnimation", true);
        String format = getStyleString(styleConfig, "gaugeFormat", null);
        if (format != null) {
            detail.put("formatter", format);
        }
        series.put("detail", detail);

        // 标题
        Map<String, Object> title = new LinkedHashMap<>();
        title.put("fontSize", getStyleNumber(styleConfig, "gaugeTitleFontSize", 14));
        series.put("title", title);

        option.put("series", List.of(series));

        return applyCustomOption(option, customOption);
    }

}
