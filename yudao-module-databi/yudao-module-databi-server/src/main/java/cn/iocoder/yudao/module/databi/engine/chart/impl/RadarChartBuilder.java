package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 雷达图构建器
 * <p>
 * indicator 从维度值构建
 * series: [{type:'radar', data:[{value:[...], name:...}]}]
 */
public class RadarChartBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "radar";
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

        // 维度字段名
        String dimField = null;
        if (dimensions != null && !dimensions.isEmpty()) {
            dimField = getDimensionFieldName(dimensions.get(0));
        }

        // 从数据中提取维度值作为 indicator
        List<Object> dimValues = extractDimensionValues(data, dimField);

        // 构建 radar indicator
        List<Map<String, Object>> indicators = new ArrayList<>();
        for (Object dimVal : dimValues) {
            Map<String, Object> ind = new LinkedHashMap<>();
            ind.put("name", dimVal != null ? dimVal.toString() : "");
            // 自动计算最大值
            if (metrics != null && !metrics.isEmpty()) {
                String metricField = getMetricFieldName(metrics.get(0));
                double maxVal = calculateMax(data, metricField);
                ind.put("max", maxVal > 0 ? maxVal * 1.2 : 100); // 留 20% 余量
            }
            indicators.add(ind);
        }

        Map<String, Object> radar = new LinkedHashMap<>();
        radar.put("indicator", indicators);
        String shape = getStyleString(styleConfig, "radarShape", "polygon");
        radar.put("shape", shape);
        option.put("radar", radar);

        // series：每个指标一个系列，每个系列一组数据
        List<Map<String, Object>> seriesDataList = new ArrayList<>();
        if (metrics != null) {
            for (Map<String, Object> metric : metrics) {
                String metricField = getMetricFieldName(metric);
                String displayName = getMetricDisplayName(metric);

                List<Object> values = extractMetricValues(data, metricField);

                Map<String, Object> seriesData = new LinkedHashMap<>();
                seriesData.put("value", values);
                seriesData.put("name", displayName);
                seriesDataList.add(seriesData);
            }
        }

        Map<String, Object> series = new LinkedHashMap<>();
        series.put("name", "");
        series.put("type", "radar");
        series.put("data", seriesDataList);

        // 填充
        if (getStyleBoolean(styleConfig, "areaFill", false)) {
            Map<String, Object> areaStyle = new LinkedHashMap<>();
            areaStyle.put("opacity", getStyleNumber(styleConfig, "areaOpacity", 0.3));
            series.put("areaStyle", areaStyle);
        }

        option.put("series", List.of(series));

        List<String> colors = getStyleStringList(styleConfig, "colors");
        if (colors != null && !colors.isEmpty()) {
            option.put("color", colors);
        }

        return applyCustomOption(option, customOption);
    }

    /**
     * 计算指标字段的最大值
     */
    private double calculateMax(List<Map<String, Object>> data, String metricField) {
        double max = 0;
        if (data != null) {
            for (Map<String, Object> row : data) {
                Object val = row.get(metricField);
                if (val instanceof Number) {
                    max = Math.max(max, ((Number) val).doubleValue());
                }
            }
        }
        return max;
    }

}
