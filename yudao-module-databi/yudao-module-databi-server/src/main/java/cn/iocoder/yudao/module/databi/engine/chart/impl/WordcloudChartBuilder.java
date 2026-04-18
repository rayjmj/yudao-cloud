package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 词云图构建器
 * <p>
 * 使用 ECharts wordCloud 扩展
 * series: [{type:'wordCloud', data:[{name, value}...]}]
 */
public class WordcloudChartBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "wordcloud";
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
        tooltip.put("show", true);
        option.put("tooltip", tooltip);

        // 维度和指标
        String dimField = null;
        if (dimensions != null && !dimensions.isEmpty()) {
            dimField = getDimensionFieldName(dimensions.get(0));
        }
        String metricField = null;
        if (metrics != null && !metrics.isEmpty()) {
            metricField = getMetricFieldName(metrics.get(0));
        }

        // 构建词云数据
        List<Map<String, Object>> wordData = new ArrayList<>();
        if (data != null && dimField != null && metricField != null) {
            for (Map<String, Object> row : data) {
                Map<String, Object> item = new LinkedHashMap<>();
                Object name = row.get(dimField);
                Object value = row.get(metricField);
                item.put("name", name != null ? name.toString() : "");
                item.put("value", value != null ? value : 0);

                // 随机颜色（前端也可自行处理）
                Map<String, Object> textStyle = new LinkedHashMap<>();
                item.put("textStyle", textStyle);

                wordData.add(item);
            }
        }

        // series
        Map<String, Object> series = new LinkedHashMap<>();
        series.put("type", "wordCloud");
        series.put("shape", getStyleString(styleConfig, "wordcloudShape", "circle"));
        series.put("left", "center");
        series.put("top", "center");
        series.put("width", "80%");
        series.put("height", "80%");
        series.put("right", null);
        series.put("bottom", null);

        // 字体大小范围
        Number minFontSize = getStyleNumber(styleConfig, "wordcloudMinFontSize", 12);
        Number maxFontSize = getStyleNumber(styleConfig, "wordcloudMaxFontSize", 60);
        series.put("sizeRange", List.of(minFontSize, maxFontSize));

        // 旋转角度范围
        Number rotationFrom = getStyleNumber(styleConfig, "wordcloudRotationFrom", -45);
        Number rotationTo = getStyleNumber(styleConfig, "wordcloudRotationTo", 45);
        series.put("rotationRange", List.of(rotationFrom, rotationTo));
        series.put("rotationStep", getStyleNumber(styleConfig, "wordcloudRotationStep", 15));

        // 网格大小
        series.put("gridSize", getStyleNumber(styleConfig, "wordcloudGridSize", 8));

        // 是否允许词语在画布边界外渲染
        series.put("drawOutOfBound", false);

        // 全局文字样式
        Map<String, Object> globalTextStyle = new LinkedHashMap<>();
        globalTextStyle.put("fontFamily", getStyleString(styleConfig, "wordcloudFontFamily", "sans-serif"));
        globalTextStyle.put("fontWeight", getStyleString(styleConfig, "wordcloudFontWeight", "bold"));
        series.put("textStyle", globalTextStyle);

        // 强调
        Map<String, Object> emphasis = new LinkedHashMap<>();
        emphasis.put("focus", "self");
        Map<String, Object> emphasisTextStyle = new LinkedHashMap<>();
        emphasisTextStyle.put("textShadowBlur", 10);
        emphasisTextStyle.put("textShadowColor", "#333");
        emphasis.put("textStyle", emphasisTextStyle);
        series.put("emphasis", emphasis);

        series.put("data", wordData);

        option.put("series", List.of(series));

        return applyCustomOption(option, customOption);
    }

}
