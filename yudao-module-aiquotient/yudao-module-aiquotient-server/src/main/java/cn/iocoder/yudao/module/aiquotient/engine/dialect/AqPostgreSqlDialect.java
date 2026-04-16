package cn.iocoder.yudao.module.aiquotient.engine.dialect;

/**
 * PostgreSQL 方言
 */
public class AqPostgreSqlDialect implements AqDialect {

    @Override
    public String getType() {
        return "postgresql";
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
        return "在 PostgreSQL 中，表名和字段名使用双引号 \" 包裹（大小写敏感时），例如 \"table_name\".\"field_name\"。如果名称是小写且不含特殊字符，可以不加引号。";
    }

    @Override
    public String getLimitRule() {
        return "使用 LIMIT N 来限制返回行数，例如 SELECT * FROM t LIMIT 100";
    }

    @Override
    public String getOtherRule() {
        return "PostgreSQL 的字符串使用单引号，类型转换使用 ::type 语法（如 '2024-01-01'::date），日期函数使用 TO_CHAR()，模式匹配使用 ILIKE（不区分大小写）";
    }

    @Override
    public String buildJdbcUrl(String host, Integer port, String dbName, String schemaName, String extraParams) {
        StringBuilder url = new StringBuilder("jdbc:postgresql://")
                .append(host).append(":").append(port).append("/").append(dbName);
        String params = "";
        if (schemaName != null && !schemaName.isEmpty()) {
            params += "currentSchema=" + schemaName;
        }
        if (extraParams != null && !extraParams.isEmpty()) {
            if (!params.isEmpty()) params += "&";
            params += extraParams;
        }
        if (!params.isEmpty()) {
            url.append("?").append(params);
        }
        return url.toString();
    }

    @Override
    public String getDriverClassName() {
        return "org.postgresql.Driver";
    }

}
