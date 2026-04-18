package cn.iocoder.yudao.module.databi.engine.executor;

import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * DataBI SQL 安全校验器
 * <p>
 * 确保 BI 查询只执行安全的 SELECT 语句，防止数据篡改和注入攻击
 */
@Component
@Slf4j
public class DatabiSqlValidator {

    /**
     * 只读查询时禁止的关键字
     */
    private static final Set<String> DANGEROUS_KEYWORDS = Set.of(
            "INSERT", "UPDATE", "DELETE", "DROP", "ALTER", "TRUNCATE",
            "GRANT", "CREATE", "MERGE", "CALL", "EXEC", "EXECUTE",
            "RENAME", "REVOKE"
    );

    /**
     * 数据填报时允许的写操作关键字
     */
    private static final Set<String> ENTRY_ALLOWED_KEYWORDS = Set.of(
            "INSERT", "UPDATE"
    );

    /**
     * 检测 LIMIT 子句的正则（不区分大小写）
     */
    private static final Pattern LIMIT_PATTERN = Pattern.compile(
            "\\bLIMIT\\s+\\d+", Pattern.CASE_INSENSITIVE
    );

    /**
     * 检测 ROWNUM 限制的正则
     */
    private static final Pattern ROWNUM_PATTERN = Pattern.compile(
            "\\bROWNUM\\s*<=\\s*\\d+", Pattern.CASE_INSENSITIVE
    );

    /**
     * 检测 FETCH NEXT 限制的正则
     */
    private static final Pattern FETCH_PATTERN = Pattern.compile(
            "\\bFETCH\\s+(FIRST|NEXT)\\s+\\d+\\s+ROWS\\s+ONLY", Pattern.CASE_INSENSITIVE
    );

    /**
     * 检测 TOP 限制的正则
     */
    private static final Pattern TOP_PATTERN = Pattern.compile(
            "\\bSELECT\\s+TOP\\s+\\d+", Pattern.CASE_INSENSITIVE
    );

    /**
     * 校验 SQL 为只读查询（SELECT），禁止所有写操作
     *
     * @param sql SQL 语句
     * @throws IllegalArgumentException 如果包含写操作
     */
    public void validateReadOnly(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL 语句不能为空");
        }

        // 1. 先尝试用 JSqlParser 解析
        try {
            Statement statement = CCJSqlParserUtil.parse(sql);
            if (!(statement instanceof Select)) {
                throw new IllegalArgumentException("SQL 语句包含危险操作，仅允许 SELECT 查询");
            }
            return; // 解析成功且为 SELECT，校验通过
        } catch (JSQLParserException e) {
            // 解析失败，降级为关键字检查
            log.debug("[DataBI] JSqlParser 解析失败，降级为关键字校验: {}", e.getMessage());
        }

        // 2. 降级：基于关键字的检查
        String upperSql = sql.trim().toUpperCase();
        // 去除注释
        String cleanSql = removeComments(upperSql);

        // 必须以 SELECT 开头（允许前导空白和括号）
        String trimmed = cleanSql.replaceAll("^[\\s(]+", "");
        if (!trimmed.startsWith("SELECT") && !trimmed.startsWith("WITH")) {
            throw new IllegalArgumentException("SQL 语句必须为 SELECT 或 WITH 查询");
        }

        // 检查危险关键字（排除子查询中合理出现的情况——但如果是独立语句级别的则拦截）
        for (String keyword : DANGEROUS_KEYWORDS) {
            // 匹配独立的关键字（前后是空白或行首/行尾）
            Pattern pattern = Pattern.compile("(?:^|[\\s;])" + keyword + "(?:\\s|$)");
            if (pattern.matcher(cleanSql).find()) {
                throw new IllegalArgumentException("SQL 语句包含危险操作: " + keyword);
            }
        }
    }

    /**
     * 校验数据填报写回 SQL，仅允许 INSERT 和 UPDATE
     *
     * @param sql SQL 语句
     * @throws IllegalArgumentException 如果包含非法操作
     */
    public void validateEntryWrite(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL 语句不能为空");
        }

        String upperSql = sql.trim().toUpperCase();
        String cleanSql = removeComments(upperSql);
        String trimmed = cleanSql.replaceAll("^[\\s(]+", "");

        // 必须以 INSERT 或 UPDATE 开头
        boolean allowed = trimmed.startsWith("INSERT") || trimmed.startsWith("UPDATE");
        if (!allowed) {
            throw new IllegalArgumentException("填报 SQL 仅允许 INSERT 和 UPDATE 操作");
        }

        // 检查是否包含危险关键字（INSERT/UPDATE 除外）
        for (String keyword : DANGEROUS_KEYWORDS) {
            if (ENTRY_ALLOWED_KEYWORDS.contains(keyword)) {
                continue;
            }
            Pattern pattern = Pattern.compile("(?:^|[\\s;])" + keyword + "(?:\\s|$)");
            if (pattern.matcher(cleanSql).find()) {
                throw new IllegalArgumentException("填报 SQL 包含危险操作: " + keyword);
            }
        }
    }

    /**
     * 确保 SQL 包含 LIMIT 限制，若无则自动追加
     *
     * @param sql      原始 SQL
     * @param maxLimit 最大行数限制
     * @param dialect  数据库方言
     * @return 带 LIMIT 的 SQL
     */
    public String ensureLimit(String sql, int maxLimit, DatabiDialect dialect) {
        if (sql == null || sql.isBlank()) {
            return sql;
        }

        String trimmedSql = sql.trim();
        // 去掉末尾分号
        if (trimmedSql.endsWith(";")) {
            trimmedSql = trimmedSql.substring(0, trimmedSql.length() - 1).trim();
        }

        // 检查是否已有 LIMIT / ROWNUM / FETCH NEXT / TOP 限制
        if (LIMIT_PATTERN.matcher(trimmedSql).find()
                || ROWNUM_PATTERN.matcher(trimmedSql).find()
                || FETCH_PATTERN.matcher(trimmedSql).find()
                || TOP_PATTERN.matcher(trimmedSql).find()) {
            return trimmedSql;
        }

        // 没有限制，通过方言追加
        return dialect.limitSql(trimmedSql, maxLimit);
    }

    /**
     * 移除 SQL 注释（单行 -- 和多行 /* * /）
     */
    private String removeComments(String sql) {
        // 移除多行注释
        String result = sql.replaceAll("/\\*.*?\\*/", " ");
        // 移除单行注释
        result = result.replaceAll("--[^\n]*", " ");
        return result.trim();
    }

}
