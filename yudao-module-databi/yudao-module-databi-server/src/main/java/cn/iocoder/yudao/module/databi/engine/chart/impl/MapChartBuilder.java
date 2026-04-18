package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 中国地图构建器
 * <p>
 * 使用 ECharts map 系列，需要前端注册中国地图 GeoJSON
 * series: [{type:'map', map:'china', data:[{name:'北京', value:100}...]}]
 */
public class MapChartBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "china_map";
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

        // visualMap
        String metricField = null;
        if (metrics != null && !metrics.isEmpty()) {
            metricField = getMetricFieldName(metrics.get(0));
        }

        if (metricField != null && data != null && !data.isEmpty()) {
            double min = Double.MAX_VALUE;
            double max = Double.MIN_VALUE;
            for (Map<String, Object> row : data) {
                Object val = row.get(metricField);
                if (val instanceof Number) {
                    double v = ((Number) val).doubleValue();
                    min = Math.min(min, v);
                    max = Math.max(max, v);
                }
            }

            Map<String, Object> visualMap = new LinkedHashMap<>();
            visualMap.put("min", min == Double.MAX_VALUE ? 0 : min);
            visualMap.put("max", max == Double.MIN_VALUE ? 100 : max);
            visualMap.put("left", "left");
            visualMap.put("top", "bottom");
            visualMap.put("calculable", true);

            List<String> inRange = getStyleStringList(styleConfig, "mapColorRange");
            if (inRange != null && inRange.size() >= 2) {
                Map<String, Object> inRangeMap = new LinkedHashMap<>();
                inRangeMap.put("color", inRange);
                visualMap.put("inRange", inRangeMap);
            } else {
                Map<String, Object> inRangeMap = new LinkedHashMap<>();
                inRangeMap.put("color", List.of("#e0f3f8", "#abd9e9", "#74add1", "#4575b4", "#313695"));
                visualMap.put("inRange", inRangeMap);
            }

            option.put("visualMap", visualMap);
        }

        // series
        String dimField = null;
        if (dimensions != null && !dimensions.isEmpty()) {
            dimField = getDimensionFieldName(dimensions.get(0));
        }

        List<Map<String, Object>> mapData = new ArrayList<>();
        if (data != null && dimField != null && metricField != null) {
            for (Map<String, Object> row : data) {
                Map<String, Object> item = new LinkedHashMap<>();
                Object name = row.get(dimField);
                Object value = row.get(metricField);
                item.put("name", name != null ? name.toString() : "");
                item.put("value", value != null ? value : 0);
                mapData.add(item);
            }
        }

        Map<String, Object> series = new LinkedHashMap<>();
        series.put("name", metricField != null ? metricField : "");
        series.put("type", "map");
        series.put("map", "china");
        series.put("roam", getStyleBoolean(styleConfig, "mapRoam", true));
        series.put("data", mapData);

        // 标签
        Map<String, Object> label = new LinkedHashMap<>();
        label.put("show", getStyleBoolean(styleConfig, "mapLabelShow", true));
        label.put("fontSize", getStyleNumber(styleConfig, "mapLabelFontSize", 10));
        series.put("label", label);

        // 选中高亮
        Map<String, Object> emphasis = new LinkedHashMap<>();
        Map<String, Object> emphasisLabel = new LinkedHashMap<>();
        emphasisLabel.put("show", true);
        emphasis.put("label", emphasisLabel);
        series.put("emphasis", emphasis);

        option.put("series", List.of(series));

        return applyCustomOption(option, customOption);
    }

}
