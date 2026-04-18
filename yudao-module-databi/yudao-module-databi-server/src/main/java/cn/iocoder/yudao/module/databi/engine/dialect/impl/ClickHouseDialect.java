package cn.iocoder.yudao.module.databi.engine.dialect.impl;

import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;

/**
 * ClickHouse 方言实现
 */
public class ClickHouseDialect implements DatabiDialect {

    @Override
    public String buildJdbcUrl(String host, int port, String dbName, String extraParams) {
        StringBuilder url = new StringBuilder("jdbc:clickhouse://")
                .append(host).append(":").append(port).append("/").append(dbName);
        if (extraParams != null && !extraParams.isBlank()) {
            url.append("?").append(extraParams);
        }
        return url.toString();
    }

    @Override
    public String driverClassName() {
        return "com.clickhouse.jdbc.ClickHouseDriver";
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
        return "SELECT name AS TABLE_NAME, comment AS TABLE_COMMENT " +
                "FROM system.tables WHERE database = '" + schema + "'";
    }

    @Override
    public String columnListSql(String schema, String table) {
        return "SELECT name AS COLUMN_NAME, type AS DATA_TYPE, comment AS COLUMN_COMMENT, " +
                "is_in_primary_key AS COLUMN_KEY, '' AS IS_NULLABLE, position AS ORDINAL_POSITION " +
                "FROM system.columns " +
                "WHERE database = '" + schema + "' AND table = '" + table + "' " +
                "ORDER BY position";
    }

    @Override
    public String mapFieldType(String nativeType) {
        if (nativeType == null) {
            return "STRING";
        }
        String upper = nativeType.toUpperCase();
        // ClickHouse Nullable 包装
        if (upper.startsWith("NULLABLE(")) {
            upper = upper.substring(9, upper.length() - 1);
        }
        if (upper.startsWith("INT") || upper.startsWith("UINT") || upper.startsWith("FLOAT")
                || upper.startsWith("DECIMAL") || upper.startsWith("NUMERIC")) {
            return "NUMBER";
        }
        if ("DATE".equals(upper) || "DATE32".equals(upper)) {
            return "DATE";
        }
        if (upper.startsWith("DATETIME")) {
            return "DATETIME";
        }
        if ("BOOL".equals(upper) || "BOOLEAN".equals(upper)) {
            return "BOOLEAN";
        }
        return "STRING";
    }

    @Override
    public String dateGranularityExpr(String column, String granularity) {
        return switch (granularity.toUpperCase()) {
            case "YEAR" -> "toString(toYear(" + column + "))";
            case "QUARTER" -> "concat(toString(toYear(" + column + ")), '-Q', toString(toQuarter(" + column + ")))";
            case "MONTH" -> "formatDateTime(" + column + ", '%Y-%m')";
            case "WEEK" -> "concat(toString(toISOYear(" + column + ")), '-W', toString(toISOWeek(" + column + ")))";
            case "DAY" -> "formatDateTime(toDate(" + column + "), '%Y-%m-%d')";
            case "HOUR" -> "formatDateTime(" + column + ", '%Y-%m-%d %H:00')";
            case "MINUTE" -> "formatDateTime(" + column + ", '%Y-%m-%d %H:%M')";
            default -> column;
        };
    }

    @Override
    public String yoyExpr(String column, String dateField) {
        return column + " - lagInFrame(" + column + ") OVER (ORDER BY subtractYears(" + dateField + ", 1))";
    }

    @Override
    public String momExpr(String column, String dateField) {
        return column + " - lagInFrame(" + column + ") OVER (ORDER BY subtractMonths(" + dateField + ", 1))";
    }

}
