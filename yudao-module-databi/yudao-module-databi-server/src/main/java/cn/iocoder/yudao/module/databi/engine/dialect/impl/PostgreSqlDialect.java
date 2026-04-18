package cn.iocoder.yudao.module.databi.engine.dialect.impl;

import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;

/**
 * PostgreSQL 方言实现
 */
public class PostgreSqlDialect implements DatabiDialect {

    @Override
    public String buildJdbcUrl(String host, int port, String dbName, String extraParams) {
        StringBuilder url = new StringBuilder("jdbc:postgresql://")
                .append(host).append(":").append(port).append("/").append(dbName);
        if (extraParams != null && !extraParams.isBlank()) {
            url.append("?").append(extraParams);
        }
        return url.toString();
    }

    @Override
    public String driverClassName() {
        return "org.postgresql.Driver";
    }

    @Override
    public String quoteIdentifier(String identifier) {
        return "\"" + identifier + "\"";
    }

    @Override
    public String limitSql(String sql, int limit) {
        return sql + " LIMIT " + limit;
    }

    @Override
    public String tableListSql(String schema) {
        return "SELECT table_name AS TABLE_NAME, " +
                "obj_description((schemaname || '.' || tablename)::regclass) AS TABLE_COMMENT " +
                "FROM pg_catalog.pg_tables WHERE schemaname = '" + schema + "'";
    }

    @Override
    public String columnListSql(String schema, String table) {
        return "SELECT c.column_name AS COLUMN_NAME, c.data_type AS DATA_TYPE, " +
                "pgd.description AS COLUMN_COMMENT, " +
                "CASE WHEN tc.constraint_type = 'PRIMARY KEY' THEN 'PRI' ELSE '' END AS COLUMN_KEY, " +
                "c.is_nullable AS IS_NULLABLE, c.ordinal_position AS ORDINAL_POSITION " +
                "FROM information_schema.columns c " +
                "LEFT JOIN pg_catalog.pg_statio_all_tables st ON st.relname = c.table_name AND st.schemaname = c.table_schema " +
                "LEFT JOIN pg_catalog.pg_description pgd ON pgd.objoid = st.relid AND pgd.objsubid = c.ordinal_position " +
                "LEFT JOIN information_schema.key_column_usage kcu ON kcu.table_schema = c.table_schema " +
                "AND kcu.table_name = c.table_name AND kcu.column_name = c.column_name " +
                "LEFT JOIN information_schema.table_constraints tc ON tc.constraint_name = kcu.constraint_name " +
                "AND tc.constraint_type = 'PRIMARY KEY' " +
                "WHERE c.table_schema = '" + schema + "' AND c.table_name = '" + table + "' " +
                "ORDER BY c.ordinal_position";
    }

    @Override
    public String mapFieldType(String nativeType) {
        if (nativeType == null) {
            return "STRING";
        }
        String upper = nativeType.toUpperCase();
        return switch (upper) {
            case "SMALLINT", "INTEGER", "BIGINT", "REAL", "DOUBLE PRECISION",
                 "NUMERIC", "DECIMAL", "SERIAL", "BIGSERIAL",
                 "SMALLSERIAL", "MONEY" -> "NUMBER";
            case "DATE" -> "DATE";
            case "TIMESTAMP WITHOUT TIME ZONE", "TIMESTAMP WITH TIME ZONE",
                 "TIMESTAMP" -> "DATETIME";
            case "BOOLEAN" -> "BOOLEAN";
            default -> "STRING";
        };
    }

    @Override
    public String dateGranularityExpr(String column, String granularity) {
        return switch (granularity.toUpperCase()) {
            case "YEAR" -> "TO_CHAR(DATE_TRUNC('year', " + column + "), 'YYYY')";
            case "QUARTER" -> "TO_CHAR(DATE_TRUNC('quarter', " + column + "), 'YYYY') || '-Q' || EXTRACT(QUARTER FROM " + column + ")";
            case "MONTH" -> "TO_CHAR(DATE_TRUNC('month', " + column + "), 'YYYY-MM')";
            case "WEEK" -> "TO_CHAR(DATE_TRUNC('week', " + column + "), 'IYYY') || '-W' || TO_CHAR(DATE_TRUNC('week', " + column + "), 'IW')";
            case "DAY" -> "TO_CHAR(DATE_TRUNC('day', " + column + "), 'YYYY-MM-DD')";
            case "HOUR" -> "TO_CHAR(DATE_TRUNC('hour', " + column + "), 'YYYY-MM-DD HH24:00')";
            case "MINUTE" -> "TO_CHAR(DATE_TRUNC('minute', " + column + "), 'YYYY-MM-DD HH24:MI')";
            default -> column;
        };
    }

    @Override
    public String yoyExpr(String column, String dateField) {
        return column + " - LAG(" + column + ") OVER (ORDER BY " + dateField + " - INTERVAL '1 year')";
    }

    @Override
    public String momExpr(String column, String dateField) {
        return column + " - LAG(" + column + ") OVER (ORDER BY " + dateField + " - INTERVAL '1 month')";
    }

}
