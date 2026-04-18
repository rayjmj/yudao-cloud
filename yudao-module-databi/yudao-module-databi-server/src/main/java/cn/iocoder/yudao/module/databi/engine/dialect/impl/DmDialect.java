package cn.iocoder.yudao.module.databi.engine.dialect.impl;

import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;

/**
 * 达梦（DM）数据库方言实现
 */
public class DmDialect implements DatabiDialect {

    @Override
    public String buildJdbcUrl(String host, int port, String dbName, String extraParams) {
        StringBuilder url = new StringBuilder("jdbc:dm://")
                .append(host).append(":").append(port);
        if (dbName != null && !dbName.isBlank()) {
            url.append("?schema=").append(dbName);
        }
        if (extraParams != null && !extraParams.isBlank()) {
            url.append(dbName != null && !dbName.isBlank() ? "&" : "?").append(extraParams);
        }
        return url.toString();
    }

    @Override
    public String driverClassName() {
        return "dm.jdbc.driver.DmDriver";
    }

    @Override
    public String quoteIdentifier(String identifier) {
        return "\"" + identifier + "\"";
    }

    @Override
    public String limitSql(String sql, int limit) {
        return "SELECT * FROM (" + sql + ") WHERE ROWNUM <= " + limit;
    }

    @Override
    public String tableListSql(String schema) {
        return "SELECT TABLE_NAME, COMMENTS AS TABLE_COMMENT " +
                "FROM all_tab_comments WHERE OWNER = '" + schema.toUpperCase() + "'";
    }

    @Override
    public String columnListSql(String schema, String table) {
        return "SELECT col.COLUMN_NAME, col.DATA_TYPE, com.COMMENTS AS COLUMN_COMMENT, " +
                "CASE WHEN pk.COLUMN_NAME IS NOT NULL THEN 'PRI' ELSE '' END AS COLUMN_KEY, " +
                "col.NULLABLE AS IS_NULLABLE, col.COLUMN_ID AS ORDINAL_POSITION " +
                "FROM all_tab_columns col " +
                "LEFT JOIN all_col_comments com ON col.OWNER = com.OWNER AND col.TABLE_NAME = com.TABLE_NAME AND col.COLUMN_NAME = com.COLUMN_NAME " +
                "LEFT JOIN (" +
                "  SELECT acc.COLUMN_NAME FROM all_cons_columns acc " +
                "  JOIN all_constraints ac ON acc.CONSTRAINT_NAME = ac.CONSTRAINT_NAME AND acc.OWNER = ac.OWNER " +
                "  WHERE ac.CONSTRAINT_TYPE = 'P' AND ac.TABLE_NAME = '" + table.toUpperCase() + "' AND ac.OWNER = '" + schema.toUpperCase() + "'" +
                ") pk ON col.COLUMN_NAME = pk.COLUMN_NAME " +
                "WHERE col.OWNER = '" + schema.toUpperCase() + "' AND col.TABLE_NAME = '" + table.toUpperCase() + "' " +
                "ORDER BY col.COLUMN_ID";
    }

    @Override
    public String mapFieldType(String nativeType) {
        if (nativeType == null) {
            return "STRING";
        }
        String upper = nativeType.toUpperCase();
        if (upper.startsWith("NUMBER") || upper.startsWith("NUMERIC") || upper.startsWith("INT")
                || upper.startsWith("FLOAT") || upper.startsWith("DOUBLE") || upper.startsWith("DECIMAL")
                || upper.startsWith("BIGINT") || upper.startsWith("SMALLINT") || upper.startsWith("TINYINT")) {
            return "NUMBER";
        }
        if ("DATE".equals(upper)) {
            return "DATETIME"; // DM DATE 与 Oracle 类似含时间部分
        }
        if (upper.startsWith("TIMESTAMP")) {
            return "DATETIME";
        }
        return "STRING";
    }

    @Override
    public String dateGranularityExpr(String column, String granularity) {
        return switch (granularity.toUpperCase()) {
            case "YEAR" -> "TO_CHAR(TRUNC(" + column + ", 'YYYY'), 'YYYY')";
            case "QUARTER" -> "TO_CHAR(" + column + ", 'YYYY') || '-Q' || TO_CHAR(" + column + ", 'Q')";
            case "MONTH" -> "TO_CHAR(TRUNC(" + column + ", 'MM'), 'YYYY-MM')";
            case "WEEK" -> "TO_CHAR(TRUNC(" + column + ", 'IW'), 'IYYY') || '-W' || TO_CHAR(" + column + ", 'IW')";
            case "DAY" -> "TO_CHAR(TRUNC(" + column + "), 'YYYY-MM-DD')";
            case "HOUR" -> "TO_CHAR(TRUNC(" + column + ", 'HH24'), 'YYYY-MM-DD HH24') || ':00'";
            case "MINUTE" -> "TO_CHAR(TRUNC(" + column + ", 'MI'), 'YYYY-MM-DD HH24:MI')";
            default -> column;
        };
    }

    @Override
    public String yoyExpr(String column, String dateField) {
        return column + " - LAG(" + column + ") OVER (ORDER BY ADD_MONTHS(" + dateField + ", -12))";
    }

    @Override
    public String momExpr(String column, String dateField) {
        return column + " - LAG(" + column + ") OVER (ORDER BY ADD_MONTHS(" + dateField + ", -1))";
    }

    @Override
    public String testConnectionSql() {
        return "SELECT 1 FROM DUAL";
    }

}
