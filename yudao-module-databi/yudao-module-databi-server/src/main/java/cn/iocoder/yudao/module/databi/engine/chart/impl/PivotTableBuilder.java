package cn.iocoder.yudao.module.databi.engine.chart.impl;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 透视表构建器
 * <p>
 * 交叉表格式，行维度×列维度→指标值
 * 输出格式:
 * <pre>
 * {
 *   "type": "pivot_table",
 *   "rowHeaders": ["2024-01", "2024-02"],
 *   "colHeaders": ["产品A", "产品B"],
 *   "cells": {"2024-01|产品A": 100, "2024-01|产品B": 200, ...},
 *   "rowDimension": "month",
 *   "colDimension": "product",
 *   "metric": "amount"
 * }
 * </pre>
 */
public class PivotTableBuilder extends ChartOptionBuilder {

    @Override
    public String chartType() {
        return "pivot_table";
    }

    @Override
    public Map<String, Object> buildOption(List<Map<String, Object>> data,
                                           List<Map<String, Object>> dimensions,
                                           List<Map<String, Object>> metrics,
                                           Map<String, Object> styleConfig,
                                           Map<String, Object> customOption) {
        Map<String, Object> option = new LinkedHashMap<>();
        option.put("type", "pivot_table");

        // 至少需要两个维度和一个指标
        String rowDimField = null;
        String colDimField = null;
        String metricField = null;

        if (dimensions != null && dimensions.size() >= 2) {
            rowDimField = getDimensionFieldName(dimensions.get(0));
            colDimField = getDimensionFieldName(dimensions.get(1));
        } else if (dimensions != null && dimensions.size() == 1) {
            // 仅一个维度，降级为普通表格
            rowDimField = getDimensionFieldName(dimensions.get(0));
        }

        if (metrics != null && !metrics.isEmpty()) {
            metricField = getMetricFieldName(metrics.get(0));
        }

        option.put("rowDimension", rowDimField);
        option.put("colDimension", colDimField);
        option.put("metric", metricField);

        // 提取行头和列头
        Set<String> rowHeaderSet = new LinkedHashSet<>();
        Set<String> colHeaderSet = new LinkedHashSet<>();
        Map<String, Object> cells = new LinkedHashMap<>();

        if (data != null) {
            for (Map<String, Object> row : data) {
                String rowKey = rowDimField != null ? String.valueOf(row.getOrDefault(rowDimField, "")) : "";
                String colKey = colDimField != null ? String.valueOf(row.getOrDefault(colDimField, "")) : "";
                Object value = metricField != null ? row.get(metricField) : null;

                rowHeaderSet.add(rowKey);
                if (colDimField != null) {
                    colHeaderSet.add(colKey);
                }

                String cellKey = colDimField != null ? (rowKey + "|" + colKey) : rowKey;
                cells.put(cellKey, value != null ? value : 0);
            }
        }

        option.put("rowHeaders", new ArrayList<>(rowHeaderSet));
        option.put("colHeaders", new ArrayList<>(colHeaderSet));
        option.put("cells", cells);

        // 汇总行列
        if (getStyleBoolean(styleConfig, "showRowTotal", false) && metricField != null) {
            Map<String, Object> rowTotals = new LinkedHashMap<>();
            for (String rowKey : rowHeaderSet) {
                double total = 0;
                for (String colKey : colHeaderSet) {
                    Object val = cells.get(rowKey + "|" + colKey);
                    if (val instanceof Number) {
                        total += ((Number) val).doubleValue();
                    }
                }
                rowTotals.put(rowKey, total);
            }
            option.put("rowTotals", rowTotals);
        }

        if (getStyleBoolean(styleConfig, "showColTotal", false) && metricField != null) {
            Map<String, Object> colTotals = new LinkedHashMap<>();
            for (String colKey : colHeaderSet) {
                double total = 0;
                for (String rowKey : rowHeaderSet) {
                    Object val = cells.get(rowKey + "|" + colKey);
                    if (val instanceof Number) {
                        total += ((Number) val).doubleValue();
                    }
                }
                colTotals.put(colKey, total);
            }
            option.put("colTotals", colTotals);
        }

        // 表格样式
        Map<String, Object> tableStyle = new LinkedHashMap<>();
        tableStyle.put("headerBgColor", getStyleString(styleConfig, "headerBgColor", "#f5f7fa"));
        tableStyle.put("fontSize", getStyleNumber(styleConfig, "tableFontSize", 14));
        tableStyle.put("border", getStyleBoolean(styleConfig, "border", true));
        option.put("tableStyle", tableStyle);

        return applyCustomOption(option, customOption);
    }

}
