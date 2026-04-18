package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 明细表构建器
 * <p>
 * 非标准 ECharts 图表，返回表格数据格式供前端渲染。
 * 输出格式:
 * <pre>
 * {
 *   "type": "detail_table",
 *   "columns": [
 *     {"field": "name", "title": "名称", "width": 120},
 *     {"field": "amount", "title": "金额", "width": 100}
 *   ],
 *   "rows": [...],
 *   "totalRows": 100,
 *   "summary": {"amount": 12345}
 * }
 * </pre>
 */
public class DetailTableBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "detail_table";
    }

    @Override
    public Map<String, Object> buildOption(List<Map<String, Object>> data,
                                           List<Map<String, Object>> dimensions,
                                           List<Map<String, Object>> metrics,
                                           Map<String, Object> styleConfig,
                                           Map<String, Object> customOption) {
        Map<String, Object> option = new LinkedHashMap<>();
        option.put("type", "detail_table");

        // 构建列定义
        List<Map<String, Object>> columns = new ArrayList<>();

        // 维度列
        if (dimensions != null) {
            for (Map<String, Object> dim : dimensions) {
                String fieldId = getStringValue(dim, "fieldId");
                String alias = getStringValue(dim, "alias");
                String displayName = getStringValue(dim, "displayName");

                if (fieldId == null || fieldId.isBlank()) {
                    continue;
                }

                Map<String, Object> col = new LinkedHashMap<>();
                col.put("field", alias != null && !alias.isBlank() ? alias : fieldId);
                col.put("title", displayName != null && !displayName.isBlank()
                        ? displayName : (alias != null && !alias.isBlank() ? alias : fieldId));
                col.put("type", "dimension");

                // 列宽
                Object width = dim.get("width");
                if (width != null) {
                    col.put("width", width);
                }

                // 对齐方式
                String align = getStringValue(dim, "align");
                if (align != null && !align.isBlank()) {
                    col.put("align", align);
                }

                columns.add(col);
            }
        }

        // 指标列
        if (metrics != null) {
            for (Map<String, Object> metric : metrics) {
                String fieldId = getStringValue(metric, "fieldId");
                String alias = getStringValue(metric, "alias");
                String displayName = getStringValue(metric, "displayName");

                if (fieldId == null || fieldId.isBlank()) {
                    continue;
                }

                Map<String, Object> col = new LinkedHashMap<>();
                col.put("field", alias != null && !alias.isBlank() ? alias : fieldId);
                col.put("title", displayName != null && !displayName.isBlank()
                        ? displayName : (alias != null && !alias.isBlank() ? alias : fieldId));
                col.put("type", "metric");

                Object width = metric.get("width");
                if (width != null) {
                    col.put("width", width);
                }

                String align = getStringValue(metric, "align");
                col.put("align", align != null && !align.isBlank() ? align : "right");

                // 数值格式化
                String numberFormat = getStringValue(metric, "numberFormat");
                if (numberFormat != null && !numberFormat.isBlank()) {
                    col.put("numberFormat", numberFormat);
                }

                columns.add(col);
            }
        }

        option.put("columns", columns);
        option.put("rows", data != null ? data : new ArrayList<>());
        option.put("totalRows", data != null ? data.size() : 0);

        // 汇总行
        if (getStyleBoolean(styleConfig, "showSummary", false) && metrics != null && data != null) {
            Map<String, Object> summary = new LinkedHashMap<>();
            for (Map<String, Object> metric : metrics) {
                String metricField = getMetricFieldName(metric);
                if (metricField != null) {
                    double sum = 0;
                    for (Map<String, Object> row : data) {
                        Object val = row.get(metricField);
                        if (val instanceof Number) {
                            sum += ((Number) val).doubleValue();
                        }
                    }
                    summary.put(metricField, sum);
                }
            }
            option.put("summary", summary);
        }

        // 表格样式
        Map<String, Object> tableStyle = new LinkedHashMap<>();
        tableStyle.put("stripe", getStyleBoolean(styleConfig, "stripe", true));
        tableStyle.put("border", getStyleBoolean(styleConfig, "border", true));
        tableStyle.put("headerBgColor", getStyleString(styleConfig, "headerBgColor", "#f5f7fa"));
        tableStyle.put("fontSize", getStyleNumber(styleConfig, "tableFontSize", 14));
        option.put("tableStyle", tableStyle);

        return applyCustomOption(option, customOption);
    }

}
