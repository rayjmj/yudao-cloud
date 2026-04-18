package cn.iocoder.yudao.module.databi.engine.executor;

import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.engine.connector.DatabiConnectorManager;
import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DataBI SQL 执行器
 * <p>
 * 封装对 BI 数据源的 SQL 查询执行，返回结构化结果
 */
@Component
@Slf4j
public class DatabiSqlExecutor {

    private static final int DEFAULT_MAX_LIMIT = 10_000;

    private final DatabiConnectorManager connectorManager;
    private final DatabiSqlValidator sqlValidator;

    public DatabiSqlExecutor(DatabiConnectorManager connectorManager, DatabiSqlValidator sqlValidator) {
        this.connectorManager = connectorManager;
        this.sqlValidator = sqlValidator;
    }

    /**
     * 执行 SQL 查询，使用默认 LIMIT
     *
     * @param datasource 数据源
     * @param sql        SQL 语句
     * @return 查询结果列表，每行为 columnName → value 的 Map
     */
    public List<Map<String, Object>> execute(DatasourceDO datasource, String sql) {
        return execute(datasource, sql, DEFAULT_MAX_LIMIT);
    }

    /**
     * 执行 SQL 查询，指定最大返回行数
     *
     * @param datasource 数据源
     * @param sql        SQL 语句
     * @param limit      最大返回行数
     * @return 查询结果列表
     */
    public List<Map<String, Object>> execute(DatasourceDO datasource, String sql, int limit) {
        // 1. 安全校验
        sqlValidator.validateReadOnly(sql);

        // 2. 确保 LIMIT
        DatabiDialect dialect = connectorManager.getDialect(datasource);
        String safeSql = sqlValidator.ensureLimit(sql, limit, dialect);

        // 3. 执行查询
        DataSource dataSource = connectorManager.getDataSource(datasource);
        long startTime = System.currentTimeMillis();

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.setQueryTimeout(300); // 5 分钟超时
            stmt.setMaxRows(limit);

            try (ResultSet rs = stmt.executeQuery(safeSql)) {
                List<Map<String, Object>> result = mapResultSet(rs);
                long elapsed = System.currentTimeMillis() - startTime;
                log.debug("[DataBI] SQL executed in {}ms, rows={}, datasource={}",
                        elapsed, result.size(), datasource.getId());
                return result;
            }
        } catch (SQLException e) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("[DataBI] SQL execution failed in {}ms, datasource={}, sql={}: {}",
                    elapsed, datasource.getId(), safeSql, e.getMessage());
            throw new RuntimeException("SQL 查询执行失败: " + e.getMessage(), e);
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
                String columnLabel = metaData.getColumnLabel(i);
                Object value = rs.getObject(i);
                row.put(columnLabel, value);
            }
            result.add(row);
        }
        return result;
    }

}
