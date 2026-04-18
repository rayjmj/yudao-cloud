package cn.iocoder.yudao.module.databi.engine.query;

import cn.iocoder.yudao.module.databi.dal.dataobject.chart.ChartDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO;
import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;
import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialectFactory;
import cn.iocoder.yudao.module.databi.engine.executor.DatabiSqlValidator;
import cn.iocoder.yudao.module.databi.enums.DatasetTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 图表配置 → 可执行 SQL 构建器
 * <p>
 * 核心流程：
 * <ol>
 *   <li>获取数据集基础 SQL（直接 SQL 或 JOIN 配置生成）</li>
 *   <li>SQL 参数替换（${param} 占位符）</li>
 *   <li>构建 SELECT：维度字段 + 聚合函数包裹的指标字段</li>
 *   <li>构建 FROM：用户 SQL 包装为子查询</li>
 *   <li>构建 WHERE：合并图表筛选 + 运行时筛选</li>
 *   <li>构建 GROUP BY</li>
 *   <li>构建 ORDER BY</li>
 *   <li>追加 LIMIT</li>
 *   <li>SQL 安全校验</li>
 * </ol>
 */
@Component
@Slf4j
public class QueryBuilder {

    private static final int DEFAULT_RESULT_LIMIT = 10_000;
    private static final int DEFAULT_PREVIEW_LIMIT = 100;

    private final ParamSqlBuilder paramSqlBuilder;
    private final FilterSqlBuilder filterSqlBuilder;
    private final SortSqlBuilder sortSqlBuilder;
    private final JoinQueryBuilder joinQueryBuilder;
    private final DatabiSqlValidator sqlValidator;

    public QueryBuilder(ParamSqlBuilder paramSqlBuilder,
                        FilterSqlBuilder filterSqlBuilder,
                        SortSqlBuilder sortSqlBuilder,
                        JoinQueryBuilder joinQueryBuilder,
                        DatabiSqlValidator sqlValidator) {
        this.paramSqlBuilder = paramSqlBuilder;
        this.filterSqlBuilder = filterSqlBuilder;
        this.sortSqlBuilder = sortSqlBuilder;
        this.joinQueryBuilder = joinQueryBuilder;
        this.sqlValidator = sqlValidator;
    }

    /**
     * 根据图表配置构建可执行 SQL
     *
     * @param dataset        数据集
     * @param chart          图表
     * @param runtimeFilters 运行时筛选条件（联动/下钻/全局筛选器传入）
     * @param dialect        数据库方言
     * @return 可执行 SQL 字符串
     */
    public String buildSql(DatasetDO dataset, ChartDO chart,
                           Map<String, Object> runtimeFilters, DatabiDialect dialect) {
        // 1. 获取基础 SQL
        String baseSql = resolveBaseSql(dataset, dialect);

        // 2. 参数替换
        Map<String, Object> paramValues = runtimeFilters != null ? runtimeFilters : Collections.emptyMap();
        baseSql = paramSqlBuilder.replaceParams(baseSql, dataset.getSqlParams(), paramValues);

        // 3. 安全校验基础 SQL
        sqlValidator.validateReadOnly(baseSql);

        // 4. 构建最终查询
        List<Map<String, Object>> dimensions = chart.getDimensions() != null
                ? chart.getDimensions() : Collections.emptyList();
        List<Map<String, Object>> metrics = chart.getMetrics() != null
                ? chart.getMetrics() : Collections.emptyList();
        List<Map<String, Object>> chartFilters = chart.getFilters() != null
                ? chart.getFilters() : Collections.emptyList();
        List<Map<String, Object>> sorts = chart.getSorts() != null
                ? chart.getSorts() : Collections.emptyList();

        StringBuilder sql = new StringBuilder();

        // 4.1 SELECT 子句
        List<String> selectColumns = new ArrayList<>();
        List<String> groupByColumns = new ArrayList<>();

        // 维度字段
        for (Map<String, Object> dim : dimensions) {
            String fieldId = getStringValue(dim, "fieldId");
            String alias = getStringValue(dim, "alias");
            String granularity = getStringValue(dim, "granularity");

            if (fieldId.isBlank()) {
                continue;
            }

            String selectExpr;
            if (granularity != null && !granularity.isBlank()) {
                // 日期粒度处理
                selectExpr = dialect.dateGranularityExpr("t." + dialect.quoteIdentifier(fieldId), granularity);
            } else {
                selectExpr = "t." + dialect.quoteIdentifier(fieldId);
            }

            String columnAlias = alias != null && !alias.isBlank() ? alias : fieldId;
            selectColumns.add(selectExpr + " AS " + dialect.quoteIdentifier(columnAlias));
            groupByColumns.add(selectExpr);
        }

        // 指标字段
        for (Map<String, Object> metric : metrics) {
            String fieldId = getStringValue(metric, "fieldId");
            String alias = getStringValue(metric, "alias");
            String aggregation = getStringValue(metric, "aggregation");
            String computedExpr = getStringValue(metric, "computedExpr");

            if (fieldId.isBlank() && computedExpr.isBlank()) {
                continue;
            }

            String fieldExpr;
            if (!computedExpr.isBlank()) {
                // 计算字段：直接使用表达式
                fieldExpr = computedExpr;
            } else {
                fieldExpr = "t." + dialect.quoteIdentifier(fieldId);
            }

            String selectExpr = wrapAggregation(fieldExpr, aggregation);
            String columnAlias = alias != null && !alias.isBlank() ? alias : fieldId;
            selectColumns.add(selectExpr + " AS " + dialect.quoteIdentifier(columnAlias));
        }

        // 如果没有指定任何列，默认 SELECT *
        if (selectColumns.isEmpty()) {
            selectColumns.add("t.*");
        }

        sql.append("SELECT ").append(String.join(", ", selectColumns));

        // 4.2 FROM 子句：基础 SQL 包装为子查询
        sql.append(" FROM (").append(baseSql).append(") AS t");

        // 4.3 WHERE 子句：合并图表筛选 + 运行时筛选
        List<Map<String, Object>> mergedFilters = mergeFilters(chartFilters, runtimeFilters);
        String whereClause = filterSqlBuilder.buildWhere(mergedFilters, dialect);
        if (!whereClause.isBlank()) {
            sql.append(" WHERE ").append(whereClause);
        }

        // 4.4 GROUP BY 子句
        if (!groupByColumns.isEmpty() && !metrics.isEmpty()) {
            sql.append(" GROUP BY ").append(String.join(", ", groupByColumns));
        }

        // 4.5 ORDER BY 子句
        String orderByClause = sortSqlBuilder.buildOrderBy(sorts);
        if (!orderByClause.isBlank()) {
            sql.append(" ORDER BY ").append(orderByClause);
        }

        // 4.6 LIMIT
        int limit = chart.getResultLimit() != null && chart.getResultLimit() > 0
                ? chart.getResultLimit() : DEFAULT_RESULT_LIMIT;
        String finalSql = dialect.limitSql(sql.toString(), limit);

        log.debug("[DataBI] 图表SQL构建完成: chartId={}, dimensions={}, metrics={}, filters={}",
                chart.getId(), dimensions.size(), metrics.size(), mergedFilters.size());
        return finalSql;
    }

    /**
     * 构建数据集预览 SQL
     *
     * @param dataset 数据集
     * @param dialect 数据库方言
     * @param limit   预览行数限制
     * @return 预览 SQL
     */
    public String buildPreviewSql(DatasetDO dataset, DatabiDialect dialect, int limit) {
        String baseSql = resolveBaseSql(dataset, dialect);

        // 参数替换（使用默认值）
        baseSql = paramSqlBuilder.replaceParams(baseSql, dataset.getSqlParams(), Collections.emptyMap());

        // 安全校验
        sqlValidator.validateReadOnly(baseSql);

        int effectiveLimit = limit > 0 ? limit : DEFAULT_PREVIEW_LIMIT;
        String sql = "SELECT * FROM (" + baseSql + ") AS t";
        return dialect.limitSql(sql, effectiveLimit);
    }

    /**
     * 解析数据集基础 SQL
     */
    private String resolveBaseSql(DatasetDO dataset, DatabiDialect dialect) {
        Integer type = dataset.getType();

        // JOIN 类型数据集：通过 JoinQueryBuilder 生成 SQL
        if (type != null && type.equals(DatasetTypeEnum.JOIN.getType())) {
            Map<String, Object> joinConfig = dataset.getJoinConfig();
            if (joinConfig == null || joinConfig.isEmpty()) {
                throw new IllegalArgumentException("JOIN 类型数据集缺少 joinConfig 配置");
            }
            return joinQueryBuilder.buildJoinSql(joinConfig, dialect);
        }

        // SQL 类型数据集：直接使用 sqlContent
        String sqlContent = dataset.getSqlContent();
        if (sqlContent == null || sqlContent.isBlank()) {
            throw new IllegalArgumentException("数据集 SQL 内容不能为空, datasetId=" + dataset.getId());
        }

        // 去除末尾分号
        sqlContent = sqlContent.trim();
        if (sqlContent.endsWith(";")) {
            sqlContent = sqlContent.substring(0, sqlContent.length() - 1).trim();
        }
        return sqlContent;
    }

    /**
     * 将聚合函数包裹字段表达式
     */
    private String wrapAggregation(String fieldExpr, String aggregation) {
        if (aggregation == null || aggregation.isBlank()) {
            return fieldExpr; // 无聚合，直接返回
        }
        return switch (aggregation.toUpperCase()) {
            case "SUM", "1" -> "SUM(" + fieldExpr + ")";
            case "AVG", "2" -> "AVG(" + fieldExpr + ")";
            case "COUNT", "3" -> "COUNT(" + fieldExpr + ")";
            case "COUNT_DISTINCT", "4" -> "COUNT(DISTINCT " + fieldExpr + ")";
            case "MAX", "5" -> "MAX(" + fieldExpr + ")";
            case "MIN", "6" -> "MIN(" + fieldExpr + ")";
            default -> {
                log.warn("[DataBI] 未知聚合函数: {}, 直接使用字段表达式", aggregation);
                yield fieldExpr;
            }
        };
    }

    /**
     * 合并图表筛选 + 运行时筛选
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> mergeFilters(List<Map<String, Object>> chartFilters,
                                                    Map<String, Object> runtimeFilters) {
        List<Map<String, Object>> merged = new ArrayList<>();
        if (chartFilters != null) {
            merged.addAll(chartFilters);
        }

        if (runtimeFilters != null) {
            // 运行时筛选可能以 _filters 键传入过滤条件列表
            Object extraFilters = runtimeFilters.get("_filters");
            if (extraFilters instanceof List) {
                merged.addAll((List<Map<String, Object>>) extraFilters);
            }
        }
        return merged;
    }

    /**
     * 安全获取字符串值
     */
    private String getStringValue(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : "";
    }

}
