package cn.iocoder.yudao.module.databi.engine.chart;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ECharts Option 构建器基类
 * <p>
 * 将查询结果数据转换为 ECharts option JSON 格式。
 * 每种图表类型继承此类并实现 {@link #buildOption} 方法。
 */
public abstract class ChartOptionBuilder {

    /**
     * 返回支持的图表类型标识
     *
     * @return 图表类型字符串，对应 {@link cn.iocoder.yudao.module.databi.enums.ChartTypeEnum} 的 type
     */
    public abstract String chartType();

    /**
     * 构建 ECharts option
     *
     * @param data         查询结果数据，每行为 columnName → value 的 Map
     * @param dimensions   维度字段配置列表，每项包含 {fieldId, alias, granularity}
     * @param metrics      指标字段配置列表，每项包含 {fieldId, alias, aggregation}
     * @param styleConfig  样式配置覆盖（颜色、标签、图例位置等）
     * @param customOption 用户自定义 ECharts option（深度合并到最终结果）
     * @return ECharts option Map，可直接序列化为 JSON
     */
    public abstract Map<String, Object> buildOption(
            List<Map<String, Object>> data,
            List<Map<String, Object>> dimensions,
            List<Map<String, Object>> metrics,
            Map<String, Object> styleConfig,
            Map<String, Object> customOption);

    // ===== 通用工具方法 =====

    /**
     * 深度合并两个 Map
     * <p>
     * override 中的值覆盖 base 中同 key 的值；
     * 若同 key 都为 Map，则递归合并。
     *
     * @param base     基础 Map
     * @param override 覆盖 Map
     * @return 合并后的新 Map
     */
    @SuppressWarnings("unchecked")
    protected Map<String, Object> deepMerge(Map<String, Object> base, Map<String, Object> override) {
        if (base == null && override == null) {
            return new LinkedHashMap<>();
        }
        if (base == null) {
            return new LinkedHashMap<>(override);
        }
        if (override == null) {
            return new LinkedHashMap<>(base);
        }

        Map<String, Object> merged = new LinkedHashMap<>(base);
        for (Map.Entry<String, Object> entry : override.entrySet()) {
            String key = entry.getKey();
            Object overrideVal = entry.getValue();
            Object baseVal = merged.get(key);

            if (baseVal instanceof Map && overrideVal instanceof Map) {
                merged.put(key, deepMerge((Map<String, Object>) baseVal, (Map<String, Object>) overrideVal));
            } else {
                merged.put(key, overrideVal);
            }
        }
        return merged;
    }

    /**
     * 提取维度值列表（xAxis/legend data）
     * <p>
     * 从查询结果中按维度字段提取去重有序的值列表
     *
     * @param data           查询结果数据
     * @param dimensionField 维度字段名
     * @return 维度值列表（保持数据中出现的顺序）
     */
    protected List<Object> extractDimensionValues(List<Map<String, Object>> data, String dimensionField) {
        if (data == null || data.isEmpty() || dimensionField == null) {
            return new ArrayList<>();
        }
        Set<Object> seen = new LinkedHashSet<>();
        for (Map<String, Object> row : data) {
            Object val = row.get(dimensionField);
            if (val != null) {
                seen.add(val);
            }
        }
        return new ArrayList<>(seen);
    }

    /**
     * 提取指标值列表（series data）
     *
     * @param data        查询结果数据
     * @param metricField 指标字段名
     * @return 指标值列表（与数据行顺序一致）
     */
    protected List<Object> extractMetricValues(List<Map<String, Object>> data, String metricField) {
        if (data == null || data.isEmpty() || metricField == null) {
            return new ArrayList<>();
        }
        List<Object> values = new ArrayList<>(data.size());
        for (Map<String, Object> row : data) {
            Object val = row.get(metricField);
            values.add(val != null ? val : 0);
        }
        return values;
    }

    /**
     * 构建通用 tooltip 配置
     *
     * @param styleConfig 样式配置
     * @return tooltip Map
     */
    protected Map<String, Object> buildTooltip(Map<String, Object> styleConfig) {
        Map<String, Object> tooltip = new LinkedHashMap<>();
        String trigger = getStyleString(styleConfig, "tooltipTrigger", "axis");
        tooltip.put("trigger", trigger);
        tooltip.put("confine", true);
        return tooltip;
    }

    /**
     * 构建通用 legend 配置
     *
     * @param styleConfig 样式配置
     * @return legend Map
     */
    protected Map<String, Object> buildLegend(Map<String, Object> styleConfig) {
        Map<String, Object> legend = new LinkedHashMap<>();
        boolean show = getStyleBoolean(styleConfig, "legendShow", true);
        legend.put("show", show);

        String position = getStyleString(styleConfig, "legendPosition", "top");
        switch (position) {
            case "top" -> {
                legend.put("top", "auto");
                legend.put("left", "center");
                legend.put("orient", "horizontal");
            }
            case "bottom" -> {
                legend.put("bottom", "0");
                legend.put("left", "center");
                legend.put("orient", "horizontal");
            }
            case "left" -> {
                legend.put("left", "0");
                legend.put("top", "center");
                legend.put("orient", "vertical");
            }
            case "right" -> {
                legend.put("right", "0");
                legend.put("top", "center");
                legend.put("orient", "vertical");
            }
            default -> {
                legend.put("top", "auto");
                legend.put("left", "center");
            }
        }
        return legend;
    }

    /**
     * 构建通用网格配置
     */
    protected Map<String, Object> buildGrid(Map<String, Object> styleConfig) {
        Map<String, Object> grid = new LinkedHashMap<>();
        grid.put("left", getStyleString(styleConfig, "gridLeft", "10%"));
        grid.put("right", getStyleString(styleConfig, "gridRight", "10%"));
        grid.put("top", getStyleString(styleConfig, "gridTop", "60"));
        grid.put("bottom", getStyleString(styleConfig, "gridBottom", "60"));
        grid.put("containLabel", true);
        return grid;
    }

    /**
     * 获取维度字段名（使用 alias 或 fieldId）
     */
    protected String getDimensionFieldName(Map<String, Object> dimension) {
        String alias = getStringValue(dimension, "alias");
        if (alias != null && !alias.isBlank()) {
            return alias;
        }
        return getStringValue(dimension, "fieldId");
    }

    /**
     * 获取指标字段名（使用 alias 或 fieldId）
     */
    protected String getMetricFieldName(Map<String, Object> metric) {
        String alias = getStringValue(metric, "alias");
        if (alias != null && !alias.isBlank()) {
            return alias;
        }
        return getStringValue(metric, "fieldId");
    }

    /**
     * 获取指标显示名称
     */
    protected String getMetricDisplayName(Map<String, Object> metric) {
        String displayName = getStringValue(metric, "displayName");
        if (displayName != null && !displayName.isBlank()) {
            return displayName;
        }
        return getMetricFieldName(metric);
    }

    /**
     * 应用最终的样式覆盖和自定义 option 合并
     */
    protected Map<String, Object> applyCustomOption(Map<String, Object> option,
                                                     Map<String, Object> customOption) {
        if (customOption != null && !customOption.isEmpty()) {
            return deepMerge(option, customOption);
        }
        return option;
    }

    // ===== 工具方法 =====

    protected String getStringValue(Map<String, Object> map, String key) {
        if (map == null) {
            return null;
        }
        Object val = map.get(key);
        return val != null ? val.toString() : null;
    }

    protected String getStyleString(Map<String, Object> styleConfig, String key, String defaultValue) {
        if (styleConfig == null) {
            return defaultValue;
        }
        Object val = styleConfig.get(key);
        return val != null ? val.toString() : defaultValue;
    }

    protected boolean getStyleBoolean(Map<String, Object> styleConfig, String key, boolean defaultValue) {
        if (styleConfig == null) {
            return defaultValue;
        }
        Object val = styleConfig.get(key);
        if (val instanceof Boolean) {
            return (Boolean) val;
        }
        if (val != null) {
            return Boolean.parseBoolean(val.toString());
        }
        return defaultValue;
    }

    @SuppressWarnings("unchecked")
    protected List<String> getStyleStringList(Map<String, Object> styleConfig, String key) {
        if (styleConfig == null) {
            return null;
        }
        Object val = styleConfig.get(key);
        if (val instanceof List) {
            return (List<String>) val;
        }
        return null;
    }

    protected Number getStyleNumber(Map<String, Object> styleConfig, String key, Number defaultValue) {
        if (styleConfig == null) {
            return defaultValue;
        }
        Object val = styleConfig.get(key);
        if (val instanceof Number) {
            return (Number) val;
        }
        if (val != null) {
            try {
                return Double.parseDouble(val.toString());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

}
