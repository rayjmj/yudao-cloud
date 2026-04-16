package cn.iocoder.yudao.module.aiquotient.engine.dialect;

/**
 * SQL Server 方言
 */
public class AqSqlServerDialect implements AqDialect {

    @Override
    public String getType() {
        return "sqlserver";
    }

    @Override
    public String quotePrefix() {
        return "[";
    }

    @Override
    public String quoteSuffix() {
        return "]";
    }

    @Override
    public String limitClause(int limit) {
        return "OFFSET 0 ROWS FETCH NEXT " + limit + " ROWS ONLY";
    }

    @Override
    public String getQuotRule() {
        return "在 SQL Server 中，表名和字段名使用方括号 [] 包裹，例如 [table_name].[field_name]";
    }

    @Override
    public String getLimitRule() {
        return "SQL Server 2012+ 使用 OFFSET 0 ROWS FETCH NEXT N ROWS ONLY（需配合 ORDER BY），旧版本使用 TOP N";
    }

    @Override
    public String getOtherRule() {
        return "SQL Server 字符串拼接使用 + 运算符，日期函数使用 CONVERT() 和 FORMAT()，分页查询必须有 ORDER BY 子句";
    }

    @Override
    public String buildJdbcUrl(String host, Integer port, String dbName, String schemaName, String extraParams) {
        StringBuilder url = new StringBuilder("jdbc:sqlserver://")
                .append(host).append(":").append(port)
                .append(";databaseName=").append(dbName)
                .append(";encrypt=false;trustServerCertificate=true");
        if (extraParams != null && !extraParams.isEmpty()) {
            url.append(";").append(extraParams);
        }
        return url.toString();
    }

    @Override
    public String getDriverClassName() {
        return "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    }

}
