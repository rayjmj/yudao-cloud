package cn.iocoder.yudao.module.aiquotient.engine.dialect;

/**
 * Oracle 方言
 */
public class AqOracleDialect implements AqDialect {

    @Override
    public String getType() {
        return "oracle";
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
        return "FETCH NEXT " + limit + " ROWS ONLY";
    }

    @Override
    public String getQuotRule() {
        return "在 Oracle 中，表名和字段名使用双引号 \" 包裹（大小写敏感时），Oracle 默认大写。例如 \"TABLE_NAME\".\"FIELD_NAME\"";
    }

    @Override
    public String getLimitRule() {
        return "Oracle 12c+ 使用 FETCH NEXT N ROWS ONLY，例如 SELECT * FROM t FETCH NEXT 100 ROWS ONLY。旧版本使用 WHERE ROWNUM <= N";
    }

    @Override
    public String getOtherRule() {
        return "Oracle 日期使用 TO_DATE('2024-01-01', 'YYYY-MM-DD')，字符串拼接使用 || 运算符，不支持 LIMIT 关键字";
    }

    @Override
    public String buildJdbcUrl(String host, Integer port, String dbName, String schemaName, String extraParams) {
        StringBuilder url = new StringBuilder("jdbc:oracle:thin:@//")
                .append(host).append(":").append(port).append("/").append(dbName);
        if (extraParams != null && !extraParams.isEmpty()) {
            url.append("?").append(extraParams);
        }
        return url.toString();
    }

    @Override
    public String getDriverClassName() {
        return "oracle.jdbc.OracleDriver";
    }

}
