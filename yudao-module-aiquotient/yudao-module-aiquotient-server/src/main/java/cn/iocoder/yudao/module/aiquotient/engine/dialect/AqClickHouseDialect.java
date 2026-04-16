package cn.iocoder.yudao.module.aiquotient.engine.dialect;

/**
 * ClickHouse 方言
 */
public class AqClickHouseDialect implements AqDialect {

    @Override
    public String getType() {
        return "clickhouse";
    }

    @Override
    public String quotePrefix() {
        return "\"";
    }

    @Override
    public String quoteSuffix() {
        return "\"";
    }

    @Override
    public String limitClause(int limit) {
        return "LIMIT " + limit;
    }

    @Override
    public String getQuotRule() {
        return "在 ClickHouse 中，表名和字段名使用双引号 \" 包裹，也支持反引号 `";
    }

    @Override
    public String getLimitRule() {
        return "使用 LIMIT N 来限制返回行数";
    }

    @Override
    public String getOtherRule() {
        return "ClickHouse 是列式存储，擅长聚合查询。使用 toDate()/toDateTime() 转换日期，字符串函数如 lower()/upper()/substring()。GROUP BY 的列必须显式列出。";
    }

    @Override
    public String buildJdbcUrl(String host, Integer port, String dbName, String schemaName, String extraParams) {
        StringBuilder url = new StringBuilder("jdbc:clickhouse://")
                .append(host).append(":").append(port).append("/").append(dbName);
        if (extraParams != null && !extraParams.isEmpty()) {
            url.append("?").append(extraParams);
        }
        return url.toString();
    }

    @Override
    public String getDriverClassName() {
        return "com.clickhouse.jdbc.ClickHouseDriver";
    }

}
