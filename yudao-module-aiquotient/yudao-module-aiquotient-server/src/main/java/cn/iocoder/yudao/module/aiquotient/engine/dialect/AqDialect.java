package cn.iocoder.yudao.module.aiquotient.engine.dialect;

/**
 * AiQuotient 数据库方言接口
 * 定义不同数据库的 SQL 差异
 */
public interface AqDialect {

    /** 数据库类型标识 */
    String getType();

    /** 字段引用前缀 */
    String quotePrefix();

    /** 字段引用后缀 */
    String quoteSuffix();

    /** LIMIT 语法 */
    String limitClause(int limit);

    /** 获取方言特有的引用规则说明（供 Prompt 使用） */
    String getQuotRule();

    /** 获取方言特有的 LIMIT 规则说明（供 Prompt 使用） */
    String getLimitRule();

    /** 获取方言的其他规则说明（供 Prompt 使用） */
    String getOtherRule();

    /** 构建 JDBC URL */
    String buildJdbcUrl(String host, Integer port, String dbName, String schemaName, String extraParams);

    /** 获取 JDBC 驱动类名 */
    String getDriverClassName();

    /** 引用字段名 */
    default String quote(String identifier) {
        return quotePrefix() + identifier + quoteSuffix();
    }

}
