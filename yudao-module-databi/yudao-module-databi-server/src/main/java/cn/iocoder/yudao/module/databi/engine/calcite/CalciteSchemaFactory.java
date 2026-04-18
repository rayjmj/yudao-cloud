package cn.iocoder.yudao.module.databi.engine.calcite;

import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.engine.connector.DatabiConnectorManager;
import lombok.extern.slf4j.Slf4j;
import org.apache.calcite.adapter.jdbc.JdbcSchema;
import org.apache.calcite.jdbc.CalciteSchema;
import org.apache.calcite.schema.SchemaPlus;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * DataBI Calcite Schema 工厂
 * <p>
 * 将 BI 数据源的 HikariDataSource 包装为 Apache Calcite 的 JdbcSchema，
 * 为跨源 JOIN 查询提供虚拟 SQL 层的基础支持。
 * <p>
 * 当前为基础占位实现，完整的 Calcite 跨源集成需要额外的配置和调优。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class CalciteSchemaFactory {

    private final DatabiConnectorManager connectorManager;

    public CalciteSchemaFactory(DatabiConnectorManager connectorManager) {
        this.connectorManager = connectorManager;
    }

    /**
     * 为指定数据源创建 Calcite JdbcSchema
     *
     * @param parentSchema 父 Schema（Calcite rootSchema）
     * @param schemaName   Schema 名称（在 Calcite 中的别名）
     * @param datasource   BI 数据源
     * @return JdbcSchema 实例
     */
    public JdbcSchema createSchema(SchemaPlus parentSchema, String schemaName, DatasourceDO datasource) {
        DataSource dataSource = connectorManager.getDataSource(datasource);
        String dbType = mapToCalciteDialect(datasource.getType());

        JdbcSchema jdbcSchema = JdbcSchema.create(
                parentSchema,
                schemaName,
                dataSource,
                null, // catalog
                datasource.getDbName() // schema
        );

        log.info("[DataBI] 创建 Calcite JdbcSchema: schemaName={}, datasourceId={}, dbType={}",
                schemaName, datasource.getId(), dbType);
        return jdbcSchema;
    }

    /**
     * 映射 BI 数据源类型到 Calcite SqlDialect 名称
     */
    private String mapToCalciteDialect(String datasourceType) {
        if (datasourceType == null) {
            return "UNKNOWN";
        }
        return switch (datasourceType.toLowerCase()) {
            case "mysql" -> "MYSQL";
            case "postgresql" -> "POSTGRESQL";
            case "oracle" -> "ORACLE";
            case "sqlserver" -> "MSSQL";
            case "clickhouse" -> "CLICKHOUSE";
            default -> datasourceType.toUpperCase();
        };
    }

}
