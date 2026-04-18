package cn.iocoder.yudao.module.databi.engine.query;

import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 多表关联 SQL 构建器
 * <p>
 * 将数据集的 joinConfig 配置解析并生成 JOIN SQL
 * <p>
 * joinConfig 格式:
 * <pre>
 * {
 *   "tables": [
 *     {"alias": "t0", "tableName": "orders"},
 *     {"alias": "t1", "tableName": "customers"}
 *   ],
 *   "joins": [
 *     {
 *       "type": "LEFT",
 *       "leftTable": "t0",
 *       "rightTable": "t1",
 *       "on": [
 *         {"leftField": "customer_id", "rightField": "id"}
 *       ]
 *     }
 *   ]
 * }
 * </pre>
 */
@Component
@Slf4j
public class JoinQueryBuilder {

    private static final Set<String> VALID_JOIN_TYPES = Set.of(
            "LEFT", "INNER", "RIGHT", "FULL",
            "LEFT OUTER", "RIGHT OUTER", "FULL OUTER", "CROSS"
    );

    /**
     * 根据 JOIN 配置生成 SQL
     *
     * @param joinConfig JOIN 配置
     * @param dialect    数据库方言
     * @return 生成的 JOIN SQL（SELECT ... FROM ... JOIN ...）
     */
    @SuppressWarnings("unchecked")
    public String buildJoinSql(Map<String, Object> joinConfig, DatabiDialect dialect) {
        if (joinConfig == null || joinConfig.isEmpty()) {
            throw new IllegalArgumentException("JOIN 配置不能为空");
        }

        // 1. 解析表配置
        List<Map<String, Object>> tables = getList(joinConfig, "tables");
        if (tables.isEmpty()) {
            throw new IllegalArgumentException("JOIN 配置中 tables 不能为空");
        }

        // 2. 解析 JOIN 配置
        List<Map<String, Object>> joins = getList(joinConfig, "joins");

        // 3. 构建 SELECT 子句：默认选择所有表的所有列
        String selectClause = tables.stream()
                .map(t -> getStringValue(t, "alias") + ".*")
                .collect(Collectors.joining(", "));

        // 4. 构建 FROM 子句：第一张表作为主表
        Map<String, Object> primaryTable = tables.get(0);
        String primaryTableName = dialect.quoteIdentifier(getStringValue(primaryTable, "tableName"));
        String primaryAlias = getStringValue(primaryTable, "alias");

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ").append(selectClause);
        sql.append(" FROM ").append(primaryTableName).append(" ").append(primaryAlias);

        // 5. 构建 JOIN 子句
        for (Map<String, Object> join : joins) {
            String joinType = normalizeJoinType(getStringValue(join, "type"));
            String rightTableAlias = getStringValue(join, "rightTable");
            String leftTableAlias = getStringValue(join, "leftTable");

            // 查找右表的真实表名
            String rightTableName = findTableName(tables, rightTableAlias);
            if (rightTableName == null) {
                throw new IllegalArgumentException("JOIN 配置中找不到表别名: " + rightTableAlias);
            }

            sql.append(" ").append(joinType).append(" JOIN ")
               .append(dialect.quoteIdentifier(rightTableName))
               .append(" ").append(rightTableAlias);

            // 构建 ON 条件
            List<Map<String, Object>> onConditions = getList(join, "on");
            if (!onConditions.isEmpty()) {
                List<String> onParts = onConditions.stream()
                        .map(cond -> {
                            String leftField = getStringValue(cond, "leftField");
                            String rightField = getStringValue(cond, "rightField");
                            return leftTableAlias + "." + dialect.quoteIdentifier(leftField)
                                    + " = "
                                    + rightTableAlias + "." + dialect.quoteIdentifier(rightField);
                        })
                        .collect(Collectors.toList());
                sql.append(" ON ").append(String.join(" AND ", onParts));
            }
        }

        String result = sql.toString();
        log.debug("[DataBI] JOIN SQL 构建完成: tables={}, joins={}", tables.size(), joins.size());
        return result;
    }

    /**
     * 标准化 JOIN 类型
     */
    private String normalizeJoinType(String type) {
        if (type == null || type.isBlank()) {
            return "LEFT"; // 默认左连接
        }
        String upper = type.trim().toUpperCase();
        if (VALID_JOIN_TYPES.contains(upper)) {
            return upper;
        }
        // 兼容简写
        return switch (upper) {
            case "LEFT_OUTER" -> "LEFT OUTER";
            case "RIGHT_OUTER" -> "RIGHT OUTER";
            case "FULL_OUTER" -> "FULL OUTER";
            default -> {
                log.warn("[DataBI] 未知 JOIN 类型 '{}', 降级为 LEFT", type);
                yield "LEFT";
            }
        };
    }

    /**
     * 根据别名查找真实表名
     */
    private String findTableName(List<Map<String, Object>> tables, String alias) {
        for (Map<String, Object> table : tables) {
            if (alias.equals(getStringValue(table, "alias"))) {
                return getStringValue(table, "tableName");
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> getList(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val instanceof List) {
            return (List<Map<String, Object>>) val;
        }
        return Collections.emptyList();
    }

    private String getStringValue(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : "";
    }

}
