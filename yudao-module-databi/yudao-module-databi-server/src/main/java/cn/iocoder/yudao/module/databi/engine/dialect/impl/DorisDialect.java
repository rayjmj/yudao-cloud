package cn.iocoder.yudao.module.databi.engine.dialect.impl;

import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;

/**
 * Doris 方言实现
 * <p>
 * Doris 兼容 MySQL 协议，大部分 SQL 语法与 MySQL 一致，
 * 使用 MySQL JDBC 驱动连接。
 */
public class DorisDialect implements DatabiDialect {

    @Override
    public String buildJdbcUrl(String host, int port, String dbName, String extraParams) {
        StringBuilder url = new StringBuilder("jdbc:mysql://")
                .append(host).append(":").append(port).append("/").append(dbName);
        if (extraParams != null && !extraParams.isBlank()) {
            url.append("?").append(extraParams);
        }
        return url.toString();
    }

    @Override
    public String driverClassName() {
        return "com.mysql.cj.jdbc.Driver";
    }

    @Override
    public String quoteIdentifier(String identifier) {
        return "`" + identifier + "`";
    }

    @Override
    public String limitSql(String sql, int limit) {
        return sql + " LIMIT " + limit;
    }

    @Override
    public String tableListSql(String schema) {
        return "SELECT TABLE_NAME, TABLE_COMMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA = '" + schema + "'";
    }

    @Override
    public String columnListSql(String schema, String table) {
        return "SELECT COLUMN_NAME, DATA_TYPE, COLUMN_COMMENT, COLUMN_KEY, IS_NULLABLE, ORDINAL_POSITION " +
                "FROM information_schema.COLUMNS " +
                "WHERE TABLE_SCHEMA = '" + schema + "' AND TABLE_NAME = '" + table + "' " +
                "ORDER BY ORDINAL_POSITION";
    }

    @Override
    public String mapFieldType(String nativeType) {
        if (nativeType == null) {
            return "STRING";
        }
        String upper = nativeType.toUpperCase();
        return switch (upper) {
            case "TINYINT", "SMALLINT", "INT", "BIGINT", "LARGEINT",
                 "FLOAT", "DOUBLE", "DECIMAL" -> "NUMBER";
            case "DATE" -> "DATE";
            case "DATETIME" -> "DATETIME";
            case "BOOLEAN" -> "BOOLEAN";
            default -> "STRING";
        };
    }

    @Override
    public String dateGranularityExpr(String column, String granularity) {
        return switch (granularity.toUpperCase()) {
            case "YEAR" -> "DATE_FORMAT(" + column + ", '%Y')";
            case "QUARTER" -> "CONCAT(YEAR(" + column + "), '-Q', QUARTER(" + column + "))";
            case "MONTH" -> "DATE_FORMAT(" + column + ", '%Y-%m')";
            case "WEEK" -> "DATE_FORMAT(" + column + ", '%x-W%v')";
            case "DAY" -> "DATE_FORMAT(" + column + ", '%Y-%m-%d')";
            case "HOUR" -> "DATE_FORMAT(" + column + ", '%Y-%m-%d %H:00')";
            case "MINUTE" -> "DATE_FORMAT(" + column + ", '%Y-%m-%d %H:%i')";
            default -> column;
        };
    }

    @Override
    public String yoyExpr(String column, String dateField) {
        return column + " - LAG(" + column + ") OVER (ORDER BY " + dateField + " - INTERVAL 1 YEAR)";
    }

    @Override
    public String momExpr(String column, String dateField) {
        return column + " - LAG(" + column + ") OVER (ORDER BY " + dateField + " - INTERVAL 1 MONTH)";
    }

}
