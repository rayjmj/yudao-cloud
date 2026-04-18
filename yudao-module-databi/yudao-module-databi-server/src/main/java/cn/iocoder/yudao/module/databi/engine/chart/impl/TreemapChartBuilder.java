package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 矩形树图构建器
 * <p>
 * 层级数据展示，维度作为名称，指标作为面积大小
 * series: [{type:'treemap', data:[{name, value, children:[...]}]}]
 */
public class TreemapChartBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "treemap";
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
        tooltip.put("formatter", "{b}: {c}");
        option.put("tooltip", tooltip);

        // 维度和指标
        String dimField = null;
        String secondDimField = null;
        String metricField = null;

        if (dimensions != null && !dimensions.isEmpty()) {
            dimField = getDimensionFieldName(dimensions.get(0));
            if (dimensions.size() > 1) {
                secondDimField = getDimensionFieldName(dimensions.get(1));
            }
        }
        if (metrics != null && !metrics.isEmpty()) {
            metricField = getMetricFieldName(metrics.get(0));
        }

        // 构建 treemap data
        List<Map<String, Object>> treemapData;
        if (secondDimField != null && data != null) {
            // 两级维度：第一维度作为父节点，第二维度作为子节点
            treemapData = buildHierarchicalData(data, dimField, secondDimField, metricField);
        } else {
            // 单级维度：扁平数据
            treemapData = buildFlatData(data, dimField, metricField);
        }

        // series
        Map<String, Object> series = new LinkedHashMap<>();
        series.put("name", metricField != null ? metricField : "treemap");
        series.put("type", "treemap");
        series.put("data", treemapData);
        series.put("roam", getStyleBoolean(styleConfig, "treemapRoam", false));
        series.put("width", "90%");
        series.put("height", "80%");

        // 面包屑导航
        Map<String, Object> breadcrumb = new LinkedHashMap<>();
        breadcrumb.put("show", getStyleBoolean(styleConfig, "breadcrumbShow", true));
        series.put("breadcrumb", breadcrumb);

        // 标签
        Map<String, Object> label = new LinkedHashMap<>();
        label.put("show", true);
        label.put("formatter", "{b}");
        series.put("label", label);

        // 层级样式
        List<Map<String, Object>> levels = new ArrayList<>();
        Map<String, Object> level0 = new LinkedHashMap<>();
        Map<String, Object> level0ItemStyle = new LinkedHashMap<>();
        level0ItemStyle.put("borderWidth", 2);
        level0ItemStyle.put("borderColor", "#fff");
        level0ItemStyle.put("gapWidth", 2);
        level0.put("itemStyle", level0ItemStyle);
        levels.add(level0);

        Map<String, Object> level1 = new LinkedHashMap<>();
        Map<String, Object> level1ItemStyle = new LinkedHashMap<>();
        level1ItemStyle.put("borderWidth", 1);
        level1ItemStyle.put("gapWidth", 1);
        level1.put("itemStyle", level1ItemStyle);
        levels.add(level1);

        series.put("levels", levels);

        option.put("series", List.of(series));

        List<String> colors = getStyleStringList(styleConfig, "colors");
        if (colors != null && !colors.isEmpty()) {
            option.put("color", colors);
        }

        return applyCustomOption(option, customOption);
    }

    /**
     * 构建两级层次数据
     */
    private List<Map<String, Object>> buildHierarchicalData(List<Map<String, Object>> data,
                                                             String parentField, String childField,
                                                             String metricField) {
        // 按父维度分组
        Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
        for (Map<String, Object> row : data) {
            String parentKey = String.valueOf(row.getOrDefault(parentField, ""));
            grouped.computeIfAbsent(parentKey, k -> new ArrayList<>()).add(row);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<Map<String, Object>>> entry : grouped.entrySet()) {
            Map<String, Object> parentNode = new LinkedHashMap<>();
            parentNode.put("name", entry.getKey());

            List<Map<String, Object>> children = new ArrayList<>();
            for (Map<String, Object> row : entry.getValue()) {
                Map<String, Object> child = new LinkedHashMap<>();
                child.put("name", String.valueOf(row.getOrDefault(childField, "")));
                child.put("value", metricField != null ? row.getOrDefault(metricField, 0) : 0);
                children.add(child);
            }
            parentNode.put("children", children);
            result.add(parentNode);
        }
        return result;
    }

    /**
     * 构建扁平数据
     */
    private List<Map<String, Object>> buildFlatData(List<Map<String, Object>> data,
                                                     String dimField, String metricField) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (data == null) {
            return result;
        }
        for (Map<String, Object> row : data) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", dimField != null ? String.valueOf(row.getOrDefault(dimField, "")) : "");
            item.put("value", metricField != null ? row.getOrDefault(metricField, 0) : 0);
            result.add(item);
        }
        return result;
    }

}
