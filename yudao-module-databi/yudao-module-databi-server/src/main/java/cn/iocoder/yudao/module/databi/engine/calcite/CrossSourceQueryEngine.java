package cn.iocoder.yudao.module.databi.engine.calcite;

import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.dal.mysql.datasource.DatasourceMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.calcite.jdbc.CalciteConnection;
import org.apache.calcite.schema.SchemaPlus;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.*;

/**
 * DataBI 跨源查询引擎
 * <p>
 * 使用 Apache Calcite 创建虚拟 SQL 层，将多个 BI 数据源注册为不同的 Schema，
 * 支持跨数据源的 SQL JOIN 查询。
 * <p>
 * 当前为占位实现，包含基本的 Calcite 连接和查询流程框架。
 * 实际生产使用需要处理类型映射、性能优化、连接池管理等问题。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class CrossSourceQueryEngine {

    private final CalciteSchemaFactory schemaFactory;
    private final DatasourceMapper datasourceMapper;

    public CrossSourceQueryEngine(CalciteSchemaFactory schemaFactory,
                                   DatasourceMapper datasourceMapper) {
        this.schemaFactory = schemaFactory;
        this.datasourceMapper = datasourceMapper;
    }

    /**
     * 执行跨源查询
     * <p>
     * 将指定的数据源注册为 Calcite Schema，然后在虚拟 SQL 层执行跨源查询。
     *
     * @param sql           跨源 SQL 语句（使用 schema.table 引用不同数据源的表）
     * @param datasourceIds 参与查询的数据源编号列表
     * @return 查询结果
     */
    public List<Map<String, Object>> executeQuery(String sql, List<Long> datasourceIds) {
        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL 语句不能为空");
        }
        if (datasourceIds == null || datasourceIds.isEmpty()) {
            throw new IllegalArgumentException("数据源列表不能为空");
        }

        log.info("[DataBI] 执行跨源查询: datasources={}, sql={}", datasourceIds, sql);

        try {
            // 1. 创建 Calcite 连接
            Properties info = new Properties();
            info.setProperty("lex", "MYSQL"); // 使用 MySQL 词法分析
            Connection connection = DriverManager.getConnection("jdbc:calcite:", info);
            CalciteConnection calciteConnection = connection.unwrap(CalciteConnection.class);
            SchemaPlus rootSchema = calciteConnection.getRootSchema();

            // 2. 注册所有数据源为 Schema
            for (Long dsId : datasourceIds) {
                DatasourceDO datasource = datasourceMapper.selectById(dsId);
                if (datasource == null) {
                    log.warn("[DataBI] 跨源查询: 数据源不存在, dsId={}", dsId);
                    continue;
                }
                String schemaName = "ds_" + dsId;
                schemaFactory.createSchema(rootSchema, schemaName, datasource);
            }

            // 3. 执行查询
            try (Statement stmt = calciteConnection.createStatement()) {
                stmt.setQueryTimeout(300);
                try (ResultSet rs = stmt.executeQuery(sql)) {
                    List<Map<String, Object>> result = mapResultSet(rs);
                    log.info("[DataBI] 跨源查询完成: rows={}", result.size());
                    return result;
                }
            } finally {
                calciteConnection.close();
            }

        } catch (SQLException e) {
            log.error("[DataBI] 跨源查询失败: sql={}, error={}", sql, e.getMessage(), e);
            throw new RuntimeException("跨源数据集查询失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将 ResultSet 映射为 List<Map<String, Object>>
     */
    private List<Map<String, Object>> mapResultSet(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();
        List<Map<String, Object>> result = new ArrayList<>();

        while (rs.next()) {
            Map<String, Object> row = new LinkedHashMap<>(columnCount);
            for (int i = 1; i <= columnCount; i++) {
                String label = metaData.getColumnLabel(i);
                Object value = rs.getObject(i);
                row.put(label, value);
            }
            result.add(row);
        }
        return result;
    }

}
