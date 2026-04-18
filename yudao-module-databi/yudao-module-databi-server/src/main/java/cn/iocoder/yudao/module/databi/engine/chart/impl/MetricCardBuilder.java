package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 指标卡构建器
 * <p>
 * 非标准 ECharts 图表，返回自定义格式供前端渲染。
 * 输出格式:
 * <pre>
 * {
 *   "type": "metric_card",
 *   "cards": [
 *     {
 *       "name": "销售额",
 *       "value": 12345.67,
 *       "prefix": "¥",
 *       "suffix": "元",
 *       "trend": "up",
 *       "trendValue": 12.5
 *     }
 *   ]
 * }
 * </pre>
 */
public class MetricCardBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "metric_card";
    }

    @Override
    public Map<String, Object> buildOption(List<Map<String, Object>> data,
                                           List<Map<String, Object>> dimensions,
                                           List<Map<String, Object>> metrics,
                                           Map<String, Object> styleConfig,
                                           Map<String, Object> customOption) {
        Map<String, Object> option = new LinkedHashMap<>();
        option.put("type", "metric_card");

        List<Map<String, Object>> cards = new ArrayList<>();

        if (metrics != null && data != null && !data.isEmpty()) {
            Map<String, Object> firstRow = data.get(0);

            for (Map<String, Object> metric : metrics) {
                String metricField = getMetricFieldName(metric);
                String displayName = getMetricDisplayName(metric);

                Map<String, Object> card = new LinkedHashMap<>();
                card.put("name", displayName);
                card.put("value", firstRow.getOrDefault(metricField, 0));

                // 前缀后缀
                String prefix = getStringValue(metric, "prefix");
                if (prefix != null && !prefix.isBlank()) {
                    card.put("prefix", prefix);
                }
                String suffix = getStringValue(metric, "suffix");
                if (suffix != null && !suffix.isBlank()) {
                    card.put("suffix", suffix);
                }

                // 数值格式化
                String numberFormat = getStringValue(metric, "numberFormat");
                if (numberFormat != null && !numberFormat.isBlank()) {
                    card.put("numberFormat", numberFormat);
                }

                // 趋势分析：如果有第二行数据，计算同比/环比
                if (data.size() > 1) {
                    Map<String, Object> secondRow = data.get(1);
                    Object currentVal = firstRow.get(metricField);
                    Object previousVal = secondRow.get(metricField);

                    if (currentVal instanceof Number && previousVal instanceof Number) {
                        double current = ((Number) currentVal).doubleValue();
                        double previous = ((Number) previousVal).doubleValue();

                        if (previous != 0) {
                            double trendValue = ((current - previous) / Math.abs(previous)) * 100;
                            card.put("trend", trendValue >= 0 ? "up" : "down");
                            card.put("trendValue", Math.round(trendValue * 100.0) / 100.0);
                        }
                    }
                }

                cards.add(card);
            }
        }

        option.put("cards", cards);

        // 样式配置
        if (styleConfig != null) {
            Map<String, Object> style = new LinkedHashMap<>();
            String bgColor = getStyleString(styleConfig, "cardBgColor", null);
            if (bgColor != null) {
                style.put("backgroundColor", bgColor);
            }
            String textColor = getStyleString(styleConfig, "cardTextColor", null);
            if (textColor != null) {
                style.put("textColor", textColor);
            }
            Number fontSize = getStyleNumber(styleConfig, "cardValueFontSize", null);
            if (fontSize != null) {
                style.put("valueFontSize", fontSize);
            }
            Number titleFontSize = getStyleNumber(styleConfig, "cardTitleFontSize", null);
            if (titleFontSize != null) {
                style.put("titleFontSize", titleFontSize);
            }
            String layout = getStyleString(styleConfig, "cardLayout", null);
            if (layout != null) {
                style.put("layout", layout);
            }
            if (!style.isEmpty()) {
                option.put("style", style);
            }
        }

        return applyCustomOption(option, customOption);
    }

}
