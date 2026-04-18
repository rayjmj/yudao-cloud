package cn.iocoder.yudao.module.databi.engine.dialect.impl;

import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;

/**
 * SQL Server 方言实现
 */
public class SqlServerDialect implements DatabiDialect {

    @Override
    public String buildJdbcUrl(String host, int port, String dbName, String extraParams) {
        StringBuilder url = new StringBuilder("jdbc:sqlserver://")
                .append(host).append(":").append(port)
                .append(";databaseName=").append(dbName);
        if (extraParams != null && !extraParams.isBlank()) {
            url.append(";").append(extraParams);
        }
        return url.toString();
    }

    @Override
    public String driverClassName() {
        return "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    }

    @Override
    public String quoteIdentifier(String identifier) {
        return "[" + identifier + "]";
    }

    @Override
    public String limitSql(String sql, int limit) {
        // 使用 OFFSET-FETCH 语法（SQL Server 2012+）
        return sql + " OFFSET 0 ROWS FETCH NEXT " + limit + " ROWS ONLY";
    }

    @Override
    public String tableListSql(String schema) {
        return "SELECT t.name AS TABLE_NAME, " +
                "ISNULL(ep.value, '') AS TABLE_COMMENT " +
                "FROM sys.tables t " +
                "LEFT JOIN sys.extended_properties ep ON ep.major_id = t.object_id AND ep.minor_id = 0 AND ep.name = 'MS_Description' " +
                "WHERE SCHEMA_NAME(t.schema_id) = '" + schema + "'";
    }

    @Override
    public String columnListSql(String schema, String table) {
        return "SELECT c.COLUMN_NAME, c.DATA_TYPE, " +
                "ISNULL(ep.value, '') AS COLUMN_COMMENT, " +
                "CASE WHEN pk.COLUMN_NAME IS NOT NULL THEN 'PRI' ELSE '' END AS COLUMN_KEY, " +
                "c.IS_NULLABLE, c.ORDINAL_POSITION " +
                "FROM INFORMATION_SCHEMA.COLUMNS c " +
                "LEFT JOIN sys.extended_properties ep ON ep.major_id = OBJECT_ID(c.TABLE_SCHEMA + '.' + c.TABLE_NAME) " +
                "AND ep.minor_id = c.ORDINAL_POSITION AND ep.name = 'MS_Description' " +
                "LEFT JOIN (" +
                "  SELECT ccu.COLUMN_NAME FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc " +
                "  JOIN INFORMATION_SCHEMA.CONSTRAINT_COLUMN_USAGE ccu ON tc.CONSTRAINT_NAME = ccu.CONSTRAINT_NAME " +
                "  WHERE tc.CONSTRAINT_TYPE = 'PRIMARY KEY' AND tc.TABLE_SCHEMA = '" + schema + "' AND tc.TABLE_NAME = '" + table + "'" +
                ") pk ON c.COLUMN_NAME = pk.COLUMN_NAME " +
                "WHERE c.TABLE_SCHEMA = '" + schema + "' AND c.TABLE_NAME = '" + table + "' " +
                "ORDER BY c.ORDINAL_POSITION";
    }

    @Override
    public String mapFieldType(String nativeType) {
        if (nativeType == null) {
            return "STRING";
        }
        String upper = nativeType.toUpperCase();
        return switch (upper) {
            case "TINYINT", "SMALLINT", "INT", "BIGINT", "FLOAT", "REAL",
                 "DECIMAL", "NUMERIC", "MONEY", "SMALLMONEY" -> "NUMBER";
            case "DATE" -> "DATE";
            case "DATETIME", "DATETIME2", "SMALLDATETIME", "DATETIMEOFFSET" -> "DATETIME";
            case "BIT" -> "BOOLEAN";
            default -> "STRING";
        };
    }

    @Override
    public String dateGranularityExpr(String column, String granularity) {
        return switch (granularity.toUpperCase()) {
            case "YEAR" -> "CONVERT(VARCHAR(4), " + column + ", 120)";
            case "QUARTER" -> "CONVERT(VARCHAR(4), YEAR(" + column + ")) + '-Q' + CONVERT(VARCHAR(1), DATEPART(QUARTER, " + column + "))";
            case "MONTH" -> "FORMAT(" + column + ", 'yyyy-MM')";
            case "WEEK" -> "CONVERT(VARCHAR(4), YEAR(" + column + ")) + '-W' + RIGHT('0' + CONVERT(VARCHAR(2), DATEPART(ISO_WEEK, " + column + ")), 2)";
            case "DAY" -> "CONVERT(VARCHAR(10), " + column + ", 120)";
            case "HOUR" -> "CONVERT(VARCHAR(13), " + column + ", 120) + ':00'";
            case "MINUTE" -> "CONVERT(VARCHAR(16), " + column + ", 120)";
            default -> column;
        };
    }

    @Override
    public String yoyExpr(String column, String dateField) {
        return column + " - LAG(" + column + ") OVER (ORDER BY DATEADD(YEAR, -1, " + dateField + "))";
    }

    @Override
    public String momExpr(String column, String dateField) {
        return column + " - LAG(" + column + ") OVER (ORDER BY DATEADD(MONTH, -1, " + dateField + "))";
    }

    @Override
    public String testConnectionSql() {
        return "SELECT 1";
    }

}
