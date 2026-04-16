package cn.iocoder.yudao.module.aiquotient.engine.parser;

import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import org.springframework.stereotype.Component;

/**
 * SQL 安全校验器
 * 使用 JSqlParser 解析 SQL，确保只允许 SELECT 语句
 */
@Component
@Slf4j
public class AqSqlValidator {

    /**
     * 校验 SQL 是否为只读 SELECT 语句
     *
     * @param sql SQL 语句
     * @return true 表示安全
     * @throws IllegalArgumentException 如果 SQL 不安全
     */
    public boolean validateReadOnly(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL 不能为空");
        }

        // 基础关键字检查（快速拦截）
        String upperSql = sql.toUpperCase().trim();
        String[] dangerousKeywords = {
                "INSERT ", "UPDATE ", "DELETE ", "DROP ", "ALTER ", "CREATE ",
                "TRUNCATE ", "GRANT ", "REVOKE ", "EXEC ", "EXECUTE ",
                "CALL ", "INTO OUTFILE", "INTO DUMPFILE", "LOAD_FILE",
                "BENCHMARK(", "SLEEP(", "SHUTDOWN"
        };
        for (String keyword : dangerousKeywords) {
            if (upperSql.contains(keyword)) {
                throw new IllegalArgumentException("SQL 包含危险关键字: " + keyword.trim());
            }
        }

        // JSqlParser 结构化解析
        try {
            Statement statement = CCJSqlParserUtil.parse(sql);
            if (!(statement instanceof Select)) {
                throw new IllegalArgumentException("只允许 SELECT 查询语句，当前为: " + statement.getClass().getSimpleName());
            }
            return true;
        } catch (JSQLParserException e) {
            log.warn("[validateReadOnly] SQL 解析失败: {}", e.getMessage());
            // 解析失败时用基础检查的结果
            if (upperSql.startsWith("SELECT ") || upperSql.startsWith("WITH ")) {
                log.info("[validateReadOnly] JSqlParser 解析失败但基础检查通过，放行 SQL");
                return true;
            }
            throw new IllegalArgumentException("SQL 解析失败，无法确认安全性: " + e.getMessage());
        }
    }

    /**
     * 确保 SQL 包含 LIMIT 子句，如果没有则追加
     *
     * @param sql    原始 SQL
     * @param limit  最大行数
     * @param dbType 数据库类型
     * @return 带 LIMIT 的 SQL
     */
    public String ensureLimit(String sql, int limit, String dbType) {
        // 规范化空白字符（换行/制表符 → 空格），确保能正确检测已有的 LIMIT 子句
        String normalizedUpper = sql.toUpperCase().trim().replaceAll("\\s+", " ");

        // 检查是否已有 LIMIT / FETCH / TOP
        if (normalizedUpper.contains(" LIMIT ") || normalizedUpper.endsWith(" LIMIT")
                || normalizedUpper.contains("FETCH NEXT")
                || normalizedUpper.contains("FETCH FIRST") || normalizedUpper.startsWith("SELECT TOP ")) {
            return sql;
        }

        // 根据数据库类型追加
        switch (dbType) {
            case "oracle":
                return sql + " FETCH NEXT " + limit + " ROWS ONLY";
            case "sqlserver":
                // SQL Server 需要 ORDER BY 才能用 OFFSET FETCH
                if (normalizedUpper.contains("ORDER BY")) {
                    return sql + " OFFSET 0 ROWS FETCH NEXT " + limit + " ROWS ONLY";
                } else {
                    // 改用 TOP
                    return sql.replaceFirst("(?i)SELECT ", "SELECT TOP " + limit + " ");
                }
            default: // mysql, postgresql, clickhouse, doris, dm
                return sql + " LIMIT " + limit;
        }
    }

}
