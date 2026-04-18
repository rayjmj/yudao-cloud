package cn.iocoder.yudao.module.databi.engine.query;

import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 过滤条件 SQL 构建器
 * <p>
 * 将图表/运行时的过滤配置转换为 SQL WHERE 子句
 */
@Component
@Slf4j
public class FilterSqlBuilder {

    /**
     * 构建 WHERE 子句（不含 WHERE 关键字）
     *
     * @param filters 过滤条件列表，每项包含 {fieldId, operator, values}
     * @param dialect 数据库方言
     * @return WHERE 条件字符串，多个条件以 AND 连接；若无条件返回空字符串
     */
    public String buildWhere(List<Map<String, Object>> filters, DatabiDialect dialect) {
        if (filters == null || filters.isEmpty()) {
            return "";
        }

        List<String> conditions = new ArrayList<>();
        for (Map<String, Object> filter : filters) {
            String condition = buildCondition(filter, dialect);
            if (condition != null && !condition.isBlank()) {
                conditions.add(condition);
            }
        }

        if (conditions.isEmpty()) {
            return "";
        }
        return String.join(" AND ", conditions);
    }

    /**
     * 构建单个过滤条件
     */
    @SuppressWarnings("unchecked")
    private String buildCondition(Map<String, Object> filter, DatabiDialect dialect) {
        String fieldId = getStringValue(filter, "fieldId");
        String operator = getStringValue(filter, "operator");
        Object rawValues = filter.get("values");

        if (fieldId == null || fieldId.isBlank() || operator == null || operator.isBlank()) {
            log.warn("[DataBI] 过滤条件缺少 fieldId 或 operator: {}", filter);
            return null;
        }

        // 引用字段名
        String quotedField = dialect.quoteIdentifier(fieldId);

        List<Object> values;
        if (rawValues instanceof List) {
            values = (List<Object>) rawValues;
        } else if (rawValues != null) {
            values = Collections.singletonList(rawValues);
        } else {
            values = Collections.emptyList();
        }

        return switch (operator.toLowerCase()) {
            case "eq" -> {
                requireValues(values, 1, "eq");
                yield quotedField + " = " + escapeValue(values.get(0));
            }
            case "ne" -> {
                requireValues(values, 1, "ne");
                yield quotedField + " != " + escapeValue(values.get(0));
            }
            case "gt" -> {
                requireValues(values, 1, "gt");
                yield quotedField + " > " + escapeValue(values.get(0));
            }
            case "gte" -> {
                requireValues(values, 1, "gte");
                yield quotedField + " >= " + escapeValue(values.get(0));
            }
            case "lt" -> {
                requireValues(values, 1, "lt");
                yield quotedField + " < " + escapeValue(values.get(0));
            }
            case "lte" -> {
                requireValues(values, 1, "lte");
                yield quotedField + " <= " + escapeValue(values.get(0));
            }
            case "in" -> {
                if (values.isEmpty()) {
                    yield "1 = 0"; // 空 IN 始终为 false
                }
                String inList = values.stream()
                        .map(this::escapeValue)
                        .collect(Collectors.joining(", "));
                yield quotedField + " IN (" + inList + ")";
            }
            case "not_in" -> {
                if (values.isEmpty()) {
                    yield "1 = 1"; // 空 NOT IN 始终为 true
                }
                String notInList = values.stream()
                        .map(this::escapeValue)
                        .collect(Collectors.joining(", "));
                yield quotedField + " NOT IN (" + notInList + ")";
            }
            case "like" -> {
                requireValues(values, 1, "like");
                String likeVal = escapeLikeValue(values.get(0).toString());
                yield quotedField + " LIKE '%" + likeVal + "%'";
            }
            case "not_like" -> {
                requireValues(values, 1, "not_like");
                String notLikeVal = escapeLikeValue(values.get(0).toString());
                yield quotedField + " NOT LIKE '%" + notLikeVal + "%'";
            }
            case "between" -> {
                requireValues(values, 2, "between");
                yield quotedField + " BETWEEN " + escapeValue(values.get(0))
                        + " AND " + escapeValue(values.get(1));
            }
            case "is_null" -> quotedField + " IS NULL";
            case "is_not_null" -> quotedField + " IS NOT NULL";
            default -> {
                log.warn("[DataBI] 不支持的过滤操作符: {}", operator);
                yield null;
            }
        };
    }

    /**
     * 校验 values 数量
     */
    private void requireValues(List<Object> values, int minSize, String operator) {
        if (values.size() < minSize) {
            throw new IllegalArgumentException(
                    "过滤操作符 " + operator + " 需要至少 " + minSize + " 个值，实际: " + values.size());
        }
    }

    /**
     * SQL 值转义
     */
    private String escapeValue(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof Number) {
            return value.toString();
        }
        if (value instanceof Boolean) {
            return ((Boolean) value) ? "1" : "0";
        }
        String strVal = value.toString()
                .replace("'", "''");
        return "'" + strVal + "'";
    }

    /**
     * LIKE 值转义（转义 % 和 _ 通配符）
     */
    private String escapeLikeValue(String value) {
        return value.replace("'", "''")
                    .replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
    }

    /**
     * 安全获取字符串值
     */
    private String getStringValue(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : null;
    }

}
