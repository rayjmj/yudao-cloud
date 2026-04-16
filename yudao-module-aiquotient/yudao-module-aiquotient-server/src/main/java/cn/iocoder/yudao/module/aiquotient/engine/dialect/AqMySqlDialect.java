package cn.iocoder.yudao.module.aiquotient.engine.dialect;

/**
 * MySQL 方言
 */
public class AqMySqlDialect implements AqDialect {

    @Override
    public String getType() {
        return "mysql";
    }

    @Override
    public String quotePrefix() {
        return "`";
    }

    @Override
    public String quoteSuffix() {
        return "`";
    }

    @Override
    public String limitClause(int limit) {
        return "LIMIT " + limit;
    }

    @Override
    public String getQuotRule() {
        return "在 MySQL 中，所有表名和字段名必须使用反引号 ` 包裹，例如 `table_name`.`field_name`";
    }

    @Override
    public String getLimitRule() {
        return "使用 LIMIT N 来限制返回行数，例如 SELECT * FROM `t` LIMIT 100";
    }

    @Override
    public String getOtherRule() {
        return "MySQL 的字符串使用单引号，日期格式为 'YYYY-MM-DD HH:MM:SS'，使用 DATE_FORMAT() 格式化日期";
    }

    @Override
    public String buildJdbcUrl(String host, Integer port, String dbName, String schemaName, String extraParams) {
        StringBuilder url = new StringBuilder("jdbc:mysql://")
                .append(host).append(":").append(port).append("/").append(dbName);
        url.append("?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8");
        if (extraParams != null && !extraParams.isEmpty()) {
            url.append("&").append(extraParams);
        }
        return url.toString();
    }

    @Override
    public String getDriverClassName() {
        return "com.mysql.cj.jdbc.Driver";
    }

}
