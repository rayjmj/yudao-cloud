package cn.iocoder.yudao.module.databi.engine.aggregation;

import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * DataBI 同比/环比计算器
 * <p>
 * 基于 LAG() 窗口函数生成同比 (YOY) 和环比 (MOM) 的 SQL，
 * 同时支持累计求和 (cumulative sum) 和占比 (percentage of total) 计算。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class YoyMomCalculator {

    /**
     * 构建同比 (Year-over-Year) SQL
     * <p>
     * 使用 LAG() 窗口函数获取上一年同期值，并计算同比增长率。
     * 公式: (本期值 - 上期值) / 上期值 * 100
     *
     * @param metricExpr 指标表达式（如 SUM(amount)）
     * @param dateField  日期字段名
     * @param dialect    数据库方言
     * @return 同比 SQL 片段
     */
    public String buildYoySql(String metricExpr, String dateField, DatabiDialect dialect) {
        if (metricExpr == null || dateField == null) {
            throw new IllegalArgumentException("指标表达式和日期字段不能为空");
        }

        // 使用方言的同比表达式（如果支持）
        String yoyExpr = dialect.yoyExpr(metricExpr, dateField);
        if (yoyExpr != null && !yoyExpr.isEmpty()) {
            return yoyExpr;
        }

        // 通用实现: 使用 LAG() 窗口函数
        // SELECT
        //   date_field,
        //   metric_expr AS current_value,
        //   LAG(metric_expr, 1) OVER (ORDER BY date_field) AS prev_value,
        //   CASE WHEN LAG(metric_expr, 1) OVER (ORDER BY date_field) != 0
        //     THEN (metric_expr - LAG(metric_expr, 1) OVER (ORDER BY date_field))
        //          / LAG(metric_expr, 1) OVER (ORDER BY date_field) * 100
        //     ELSE NULL
        //   END AS yoy_rate
        String quotedDate = dialect.quoteIdentifier(dateField);
        String lagExpr = String.format("LAG(%s, 1) OVER (ORDER BY %s)", metricExpr, quotedDate);

        return String.format(
                "%s AS current_value, " +
                "%s AS prev_value, " +
                "CASE WHEN %s != 0 THEN (%s - %s) / %s * 100 ELSE NULL END AS yoy_rate",
                metricExpr, lagExpr, lagExpr, metricExpr, lagExpr, lagExpr
        );
    }

    /**
     * 构建环比 (Month-over-Month) SQL
     * <p>
     * 与同比类似，但 LAG 偏移量为 1（上一个时间周期）。
     *
     * @param metricExpr 指标表达式
     * @param dateField  日期字段名
     * @param dialect    数据库方言
     * @return 环比 SQL 片段
     */
    public String buildMomSql(String metricExpr, String dateField, DatabiDialect dialect) {
        if (metricExpr == null || dateField == null) {
            throw new IllegalArgumentException("指标表达式和日期字段不能为空");
        }

        // 使用方言的环比表达式（如果支持）
        String momExpr = dialect.momExpr(metricExpr, dateField);
        if (momExpr != null && !momExpr.isEmpty()) {
            return momExpr;
        }

        // 通用实现: 使用 LAG() 窗口函数
        String quotedDate = dialect.quoteIdentifier(dateField);
        String lagExpr = String.format("LAG(%s, 1) OVER (ORDER BY %s)", metricExpr, quotedDate);

        return String.format(
                "%s AS current_value, " +
                "%s AS prev_value, " +
                "CASE WHEN %s != 0 THEN (%s - %s) / %s * 100 ELSE NULL END AS mom_rate",
                metricExpr, lagExpr, lagExpr, metricExpr, lagExpr, lagExpr
        );
    }

    /**
     * 构建累计求和 SQL 片段
     * <p>
     * 使用 SUM() OVER (ORDER BY ...) 窗口函数实现累计求和。
     *
     * @param metricExpr 指标表达式
     * @param dateField  日期字段名（排序依据）
     * @param dialect    数据库方言
     * @return 累计求和 SQL 片段
     */
    public String buildCumulativeSumSql(String metricExpr, String dateField, DatabiDialect dialect) {
        if (metricExpr == null || dateField == null) {
            throw new IllegalArgumentException("指标表达式和日期字段不能为空");
        }

        String quotedDate = dialect.quoteIdentifier(dateField);
        return String.format(
                "%s AS current_value, " +
                "SUM(%s) OVER (ORDER BY %s ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS cumulative_sum",
                metricExpr, metricExpr, quotedDate
        );
    }

    /**
     * 构建占比 SQL 片段
     * <p>
     * 计算当前行指标值占总量的百分比。
     *
     * @param metricExpr 指标表达式
     * @param dialect    数据库方言
     * @return 占比 SQL 片段
     */
    public String buildPercentOfTotalSql(String metricExpr, DatabiDialect dialect) {
        if (metricExpr == null) {
            throw new IllegalArgumentException("指标表达式不能为空");
        }

        return String.format(
                "%s AS current_value, " +
                "SUM(%s) OVER () AS total_value, " +
                "CASE WHEN SUM(%s) OVER () != 0 THEN %s / SUM(%s) OVER () * 100 ELSE NULL END AS pct_of_total",
                metricExpr, metricExpr, metricExpr, metricExpr, metricExpr
        );
    }

}
