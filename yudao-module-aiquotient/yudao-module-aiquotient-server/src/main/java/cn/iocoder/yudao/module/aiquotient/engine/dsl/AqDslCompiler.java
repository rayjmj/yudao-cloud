package cn.iocoder.yudao.module.aiquotient.engine.dsl;

import cn.iocoder.yudao.module.aiquotient.engine.dialect.AqDialect;
import cn.iocoder.yudao.module.aiquotient.engine.dsl.AqDslSpec.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DSL → SQL 确定性编译器
 * <p>
 * 将 {@link AqDslSpec} 结构化 DSL 编译为目标数据库的 SQL 语句。
 * 编译过程完全确定性（无 LLM 调用），保证：
 * <ul>
 *   <li>SQL 语法正确性</li>
 *   <li>方言自适应（引用样式、LIMIT 语法、日期函数等）</li>
 *   <li>安全性（只生成 SELECT）</li>
 * </ul>
 * </p>
 *
 * @author AiQuotient
 */
@Component
@Slf4j
public class AqDslCompiler {

    /** 默认行数上限 */
    private static final int DEFAULT_LIMIT = 1000;

    /**
     * 将 DSL 编译为 SQL
     *
     * @param dsl     DSL 规范
     * @param dialect 目标数据库方言
     * @return 可执行的 SQL 语句
     * @throws DslCompileException 编译失败时抛出
     */
    public String compile(AqDslSpec dsl, AqDialect dialect) {
        if (dsl == null) {
            throw new DslCompileException("DSL 为空");
        }
        if (!dsl.isSuccess()) {
            throw new DslCompileException("DSL 标记为失败: " + dsl.getError());
        }
        if (dsl.getSource() == null || dsl.getSource().isBlank()) {
            throw new DslCompileException("缺少主表 source");
        }

        String mode = dsl.getMode() != null ? dsl.getMode().toLowerCase() : "aggregate";

        return switch (mode) {
            case "detail" -> compileDetail(dsl, dialect);
            case "count_only" -> compileCountOnly(dsl, dialect);
            default -> compileAggregate(dsl, dialect);
        };
    }

    // ======================== 聚合查询编译 ========================

    /**
     * 编译聚合模式查询
     * <p>
     * 生成形如：SELECT dims, AGG(measures) FROM ... JOIN ... WHERE ... GROUP BY dims HAVING ... ORDER BY ... LIMIT ...
     * </p>
     */
    private String compileAggregate(AqDslSpec dsl, AqDialect dialect) {
        StringBuilder sql = new StringBuilder();

        // SELECT: dimensions + measures
        sql.append("SELECT ");
        List<String> selectParts = new ArrayList<>();

        // 维度列
        if (dsl.getDimensions() != null) {
            for (String dim : dsl.getDimensions()) {
                selectParts.add(quoteFieldExpression(dim, dialect));
            }
        }

        // 度量列（聚合函数）
        if (dsl.getMeasures() != null) {
            for (MeasureSpec measure : dsl.getMeasures()) {
                selectParts.add(buildMeasureExpression(measure, dialect));
            }
        }

        if (selectParts.isEmpty()) {
            throw new DslCompileException("aggregate 模式至少需要 dimensions 或 measures");
        }
        sql.append(String.join(", ", selectParts));

        // FROM
        sql.append("\nFROM ").append(quoteIdentifier(dsl.getSource(), dialect));

        // JOINs
        appendJoins(sql, dsl.getJoins(), dialect);

        // WHERE
        appendWhereClause(sql, dsl.getFilters(), dialect);

        // GROUP BY
        if (dsl.getDimensions() != null && !dsl.getDimensions().isEmpty()) {
            sql.append("\nGROUP BY ");
            sql.append(dsl.getDimensions().stream()
                    .map(dim -> quoteFieldExpression(dim, dialect))
                    .collect(Collectors.joining(", ")));
        }

        // HAVING
        appendHavingClause(sql, dsl.getHaving(), dialect);

        // ORDER BY
        appendOrderByClause(sql, dsl.getSort(), dialect);

        // LIMIT
        appendLimitClause(sql, dsl.getLimit(), dialect);

        return sql.toString();
    }

    // ======================== 明细查询编译 ========================

    /**
     * 编译明细模式查询
     * <p>
     * 生成形如：SELECT field1, field2, ... FROM ... JOIN ... WHERE ... ORDER BY ... LIMIT ...
     * </p>
     */
    private String compileDetail(AqDslSpec dsl, AqDialect dialect) {
        StringBuilder sql = new StringBuilder();

        // SELECT
        sql.append("SELECT ");
        if (dsl.getDetailFields() != null && !dsl.getDetailFields().isEmpty()) {
            sql.append(dsl.getDetailFields().stream()
                    .map(f -> quoteFieldExpression(f, dialect))
                    .collect(Collectors.joining(", ")));
        } else {
            sql.append("*");
        }

        // FROM
        sql.append("\nFROM ").append(quoteIdentifier(dsl.getSource(), dialect));

        // JOINs
        appendJoins(sql, dsl.getJoins(), dialect);

        // WHERE
        appendWhereClause(sql, dsl.getFilters(), dialect);

        // ORDER BY
        appendOrderByClause(sql, dsl.getSort(), dialect);

        // LIMIT
        appendLimitClause(sql, dsl.getLimit(), dialect);

        return sql.toString();
    }

    // ======================== 计数查询编译 ========================

    /**
     * 编译仅计数模式查询
     * <p>
     * 生成形如：SELECT COUNT(*) AS total FROM ... JOIN ... WHERE ...
     * </p>
     */
    private String compileCountOnly(AqDslSpec dsl, AqDialect dialect) {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT COUNT(*) AS total");

        // FROM
        sql.append("\nFROM ").append(quoteIdentifier(dsl.getSource(), dialect));

        // JOINs
        appendJoins(sql, dsl.getJoins(), dialect);

        // WHERE
        appendWhereClause(sql, dsl.getFilters(), dialect);

        return sql.toString();
    }

    // ======================== SQL 子句构建 ========================

    /**
     * 追加 JOIN 子句
     */
    private void appendJoins(StringBuilder sql, List<JoinSpec> joins, AqDialect dialect) {
        if (joins == null || joins.isEmpty()) {
            return;
        }
        for (JoinSpec join : joins) {
            String joinType = join.getType() != null ? join.getType().toUpperCase() : "LEFT";
            if (!List.of("INNER", "LEFT", "RIGHT", "FULL").contains(joinType)) {
                joinType = "LEFT";
            }
            sql.append("\n").append(joinType).append(" JOIN ")
                    .append(quoteIdentifier(join.getTable(), dialect))
                    .append(" ON ")
                    .append(quoteFieldExpression(join.getLeftField(), dialect))
                    .append(" = ")
                    .append(quoteFieldExpression(join.getRightField(), dialect));
        }
    }

    /**
     * 追加 WHERE 子句
     */
    private void appendWhereClause(StringBuilder sql, List<FilterSpec> filters, AqDialect dialect) {
        if (filters == null || filters.isEmpty()) {
            return;
        }
        sql.append("\nWHERE ");
        List<String> conditions = new ArrayList<>();
        for (FilterSpec filter : filters) {
            String cond = buildFilterCondition(filter, dialect);
            if (cond != null) {
                conditions.add(cond);
            }
        }
        if (!conditions.isEmpty()) {
            sql.append(String.join(" AND ", conditions));
        }
    }

    /**
     * 追加 HAVING 子句
     */
    private void appendHavingClause(StringBuilder sql, List<FilterSpec> having, AqDialect dialect) {
        if (having == null || having.isEmpty()) {
            return;
        }
        sql.append("\nHAVING ");
        List<String> conditions = new ArrayList<>();
        for (FilterSpec filter : having) {
            String cond = buildFilterCondition(filter, dialect);
            if (cond != null) {
                conditions.add(cond);
            }
        }
        if (!conditions.isEmpty()) {
            sql.append(String.join(" AND ", conditions));
        }
    }

    /**
     * 追加 ORDER BY 子句
     */
    private void appendOrderByClause(StringBuilder sql, List<SortSpec> sort, AqDialect dialect) {
        if (sort == null || sort.isEmpty()) {
            return;
        }
        sql.append("\nORDER BY ");
        sql.append(sort.stream()
                .map(s -> {
                    String dir = s.getOrder() != null ? s.getOrder().toUpperCase() : "ASC";
                    if (!"ASC".equals(dir) && !"DESC".equals(dir)) {
                        dir = "ASC";
                    }
                    return quoteFieldExpression(s.getField(), dialect) + " " + dir;
                })
                .collect(Collectors.joining(", ")));
    }

    /**
     * 追加 LIMIT 子句（方言适配）
     * <p>
     * 注意：使用空格而非换行符拼接，确保 AqSqlValidator.ensureLimit() 能正确检测到
     * 已存在的 LIMIT 子句（它用 " LIMIT " 做 contains 检查）。
     * </p>
     */
    private void appendLimitClause(StringBuilder sql, Integer limit, AqDialect dialect) {
        int effectiveLimit = (limit != null && limit > 0) ? Math.min(limit, DEFAULT_LIMIT) : DEFAULT_LIMIT;
        String dbType = dialect.getType();

        switch (dbType) {
            case "oracle", "dm":
                sql.append(" FETCH NEXT ").append(effectiveLimit).append(" ROWS ONLY");
                break;
            case "sqlserver":
                // SQL Server 需要 ORDER BY 才能用 OFFSET FETCH
                if (sql.toString().toUpperCase().contains("ORDER BY")) {
                    sql.append(" OFFSET 0 ROWS FETCH NEXT ").append(effectiveLimit).append(" ROWS ONLY");
                } else {
                    // 改用 TOP — 在 SELECT 之后插入
                    int selectIdx = sql.toString().toUpperCase().indexOf("SELECT ") + 7;
                    sql.insert(selectIdx, "TOP " + effectiveLimit + " ");
                }
                break;
            default: // mysql, postgresql, clickhouse, doris
                sql.append(" LIMIT ").append(effectiveLimit);
                break;
        }
    }

    // ======================== 表达式构建 ========================

    /**
     * 构建聚合度量表达式
     * <p>
     * 例如：SUM(`orders`.`amount`) AS `total_amount`
     * </p>
     */
    private String buildMeasureExpression(MeasureSpec measure, AqDialect dialect) {
        String agg = measure.getAgg() != null ? measure.getAgg().toUpperCase() : "SUM";
        String field = quoteFieldExpression(measure.getField(), dialect);

        // 特殊处理 COUNT_DISTINCT
        String expr;
        if ("COUNT_DISTINCT".equals(agg)) {
            expr = "COUNT(DISTINCT " + field + ")";
        } else if (List.of("SUM", "COUNT", "AVG", "MAX", "MIN").contains(agg)) {
            expr = agg + "(" + field + ")";
        } else {
            // 不认识的聚合函数，尝试原样使用
            expr = agg + "(" + field + ")";
        }

        // 别名
        if (measure.getAlias() != null && !measure.getAlias().isBlank()) {
            expr += " AS " + quoteIdentifier(measure.getAlias(), dialect);
        }

        return expr;
    }

    /**
     * 构建过滤条件表达式
     */
    private String buildFilterCondition(FilterSpec filter, AqDialect dialect) {
        if (filter.getField() == null || filter.getField().isBlank()) {
            return null;
        }

        String field = quoteFieldExpression(filter.getField(), dialect);
        String op = filter.getOp() != null ? filter.getOp().toUpperCase().trim() : "=";

        return switch (op) {
            case "=", "!=", "<>", ">", ">=", "<", "<=" ->
                    field + " " + op + " " + formatValue(filter.getValue());
            case "LIKE", "NOT LIKE", "NOT_LIKE" -> {
                String sqlOp = op.replace("_", " ");
                yield field + " " + sqlOp + " " + formatValue(filter.getValue());
            }
            case "IN", "NOT IN", "NOT_IN" -> {
                String sqlOp = op.replace("_", " ");
                yield field + " " + sqlOp + " " + formatInValues(filter.getValue());
            }
            case "BETWEEN" -> {
                List<?> range = toBetweenValues(filter.getValue());
                if (range != null && range.size() == 2) {
                    yield field + " BETWEEN " + formatValue(range.get(0)) + " AND " + formatValue(range.get(1));
                }
                yield null;
            }
            case "IS_NULL", "IS NULL" -> field + " IS NULL";
            case "IS_NOT_NULL", "IS NOT NULL" -> field + " IS NOT NULL";
            default -> field + " " + op + " " + formatValue(filter.getValue());
        };
    }

    // ======================== 引用与格式化 ========================

    /**
     * 引用标识符（表名或字段名）
     * <p>
     * 例如 MySQL: `orders`，PostgreSQL: "orders"，SQL Server: [orders]
     * </p>
     */
    private String quoteIdentifier(String identifier, AqDialect dialect) {
        if (identifier == null || identifier.isBlank()) {
            return "";
        }
        // 如果已经被引用过了，不再重复引用
        if (identifier.startsWith(dialect.quotePrefix()) ||
                identifier.startsWith("`") || identifier.startsWith("\"") || identifier.startsWith("[")) {
            return identifier;
        }
        return dialect.quote(identifier);
    }

    /**
     * 引用字段表达式
     * <p>
     * 支持以下格式：
     * <ul>
     *   <li>简单字段名：amount → `amount`</li>
     *   <li>表.字段：orders.amount → `orders`.`amount`</li>
     *   <li>包含函数/表达式：DATE_FORMAT(...) → 原样保留</li>
     *   <li>别名引用（sort/having 中）：total_amount → `total_amount`</li>
     *   <li>* 通配符：原样保留</li>
     * </ul>
     * </p>
     */
    private String quoteFieldExpression(String expr, AqDialect dialect) {
        if (expr == null || expr.isBlank()) {
            return "";
        }
        String trimmed = expr.trim();

        // * 通配符
        if ("*".equals(trimmed)) {
            return "*";
        }

        // 已包含函数调用或括号 → 视为表达式，原样保留
        if (trimmed.contains("(") || trimmed.contains(")")) {
            return trimmed;
        }

        // 已经被引用 → 原样保留
        if (trimmed.startsWith(dialect.quotePrefix()) ||
                trimmed.startsWith("`") || trimmed.startsWith("\"") || trimmed.startsWith("[")) {
            return trimmed;
        }

        // 表.字段 格式
        if (trimmed.contains(".")) {
            String[] parts = trimmed.split("\\.", 2);
            return quoteIdentifier(parts[0], dialect) + "." + quoteIdentifier(parts[1], dialect);
        }

        // 简单标识符
        return quoteIdentifier(trimmed, dialect);
    }

    /**
     * 格式化值为 SQL 字面量
     */
    private String formatValue(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof Number) {
            return value.toString();
        }
        if (value instanceof Boolean) {
            return (Boolean) value ? "1" : "0";
        }
        // 字符串值 → 加单引号并转义
        String str = value.toString();
        return "'" + str.replace("'", "''") + "'";
    }

    /**
     * 格式化 IN 子句的值列表
     */
    @SuppressWarnings("unchecked")
    private String formatInValues(Object value) {
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            return "(" + list.stream()
                    .map(this::formatValue)
                    .collect(Collectors.joining(", ")) + ")";
        }
        // 如果是单个值，包装为列表
        return "(" + formatValue(value) + ")";
    }

    /**
     * 将 BETWEEN 的值解析为两元素列表
     */
    @SuppressWarnings("unchecked")
    private List<?> toBetweenValues(Object value) {
        if (value instanceof List) {
            return (List<?>) value;
        }
        return null;
    }

    // ======================== 异常类 ========================

    /**
     * DSL 编译异常
     */
    public static class DslCompileException extends RuntimeException {
        public DslCompileException(String message) {
            super(message);
        }

        public DslCompileException(String message, Throwable cause) {
            super(message, cause);
        }
    }

}
