package cn.iocoder.yudao.module.aiquotient.engine.schema;

import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * AiQuotient Schema 元数据提取器
 * 通过 JDBC DatabaseMetaData 抓取表结构和字段信息
 */
@Component
@Slf4j
public class AqSchemaIntrospector {

    /**
     * 提取数据源的所有表和字段元数据
     */
    public List<TableMeta> introspect(Connection conn, AqDatasourceDO datasource) throws SQLException {
        DatabaseMetaData metaData = conn.getMetaData();
        List<TableMeta> tables = new ArrayList<>();

        // 确定 catalog 和 schema
        String catalog = getCatalog(datasource, conn);
        String schema = getSchema(datasource);

        // 获取表列表
        try (ResultSet rs = metaData.getTables(catalog, schema, "%", new String[]{"TABLE", "VIEW"})) {
            while (rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                String tableComment = rs.getString("REMARKS");

                // 跳过系统表
                if (isSystemTable(tableName, datasource.getType())) {
                    continue;
                }

                TableMeta tableMeta = new TableMeta(tableName, tableComment, new ArrayList<>());
                tables.add(tableMeta);
            }
        }

        // 获取每个表的字段
        for (TableMeta tableMeta : tables) {
            try (ResultSet rs = metaData.getColumns(catalog, schema, tableMeta.getTableName(), "%")) {
                while (rs.next()) {
                    String fieldName = rs.getString("COLUMN_NAME");
                    String fieldType = rs.getString("TYPE_NAME");
                    String fieldComment = rs.getString("REMARKS");

                    FieldMeta fieldMeta = new FieldMeta(fieldName, fieldType, fieldComment);
                    tableMeta.getFields().add(fieldMeta);
                }
            }
        }

        log.info("[introspect] 提取完成: datasourceId={}, tables={}", datasource.getId(), tables.size());
        return tables;
    }

    /**
     * 获取数据库版本
     */
    public String getDbVersion(Connection conn) {
        try {
            DatabaseMetaData metaData = conn.getMetaData();
            return metaData.getDatabaseProductName() + " " + metaData.getDatabaseProductVersion();
        } catch (SQLException e) {
            log.warn("[getDbVersion] 获取版本失败", e);
            return null;
        }
    }

    private String getCatalog(AqDatasourceDO datasource, Connection conn) throws SQLException {
        String type = datasource.getType();
        if ("mysql".equals(type) || "doris".equals(type)) {
            return datasource.getDbName();
        }
        if ("clickhouse".equals(type)) {
            return datasource.getDbName();
        }
        return conn.getCatalog();
    }

    private String getSchema(AqDatasourceDO datasource) {
        String type = datasource.getType();
        if ("postgresql".equals(type)) {
            return datasource.getSchemaName() != null ? datasource.getSchemaName() : "public";
        }
        if ("oracle".equals(type)) {
            return datasource.getSchemaName() != null ? datasource.getSchemaName() : datasource.getUsername().toUpperCase();
        }
        if ("sqlserver".equals(type)) {
            return datasource.getSchemaName() != null ? datasource.getSchemaName() : "dbo";
        }
        if ("dm".equals(type)) {
            return datasource.getSchemaName() != null ? datasource.getSchemaName() : datasource.getUsername().toUpperCase();
        }
        return null;
    }

    private boolean isSystemTable(String tableName, String type) {
        String lower = tableName.toLowerCase();
        // MySQL 系统表
        if ("mysql".equals(type)) {
            return lower.startsWith("mysql.") || lower.startsWith("information_schema.")
                    || lower.startsWith("performance_schema.") || lower.startsWith("sys.");
        }
        // PostgreSQL 系统表
        if ("postgresql".equals(type)) {
            return lower.startsWith("pg_") || lower.startsWith("sql_");
        }
        // Oracle 系统表
        if ("oracle".equals(type)) {
            return lower.startsWith("sys_") || lower.startsWith("all_") || lower.startsWith("dba_")
                    || lower.startsWith("user_") || lower.startsWith("v$") || lower.startsWith("gv$");
        }
        return false;
    }

    /**
     * 表元数据
     */
    @Data
    @AllArgsConstructor
    public static class TableMeta {
        private String tableName;
        private String tableComment;
        private List<FieldMeta> fields;
    }

    /**
     * 字段元数据
     */
    @Data
    @AllArgsConstructor
    public static class FieldMeta {
        private String fieldName;
        private String fieldType;
        private String fieldComment;
    }

}
