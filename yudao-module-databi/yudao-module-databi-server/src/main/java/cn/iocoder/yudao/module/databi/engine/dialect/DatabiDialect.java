package cn.iocoder.yudao.module.databi.engine.dialect;

/**
 * DataBI 数据库方言接口 — 适配不同数据库的 SQL 差异
 */
public interface DatabiDialect {

    /** 构建 JDBC URL */
    String buildJdbcUrl(String host, int port, String dbName, String extraParams);

    /** JDBC 驱动类名 */
    String driverClassName();

    /** 标识符引用（反引号/双引号/方括号） */
    String quoteIdentifier(String identifier);

    /** 追加 LIMIT 子句 */
    String limitSql(String sql, int limit);

    /** 查询表列表的 SQL */
    String tableListSql(String schema);

    /** 查询字段列表的 SQL */
    String columnListSql(String schema, String table);

    /** 原生类型映射到统一类型 */
    String mapFieldType(String nativeType);

    /** 日期粒度 SQL 表达式 */
    String dateGranularityExpr(String column, String granularity);

    /** 同比 SQL 片段 */
    String yoyExpr(String column, String dateField);

    /** 环比 SQL 片段 */
    String momExpr(String column, String dateField);

    /** 测试连接的 SQL */
    default String testConnectionSql() {
        return "SELECT 1";
    }

}
