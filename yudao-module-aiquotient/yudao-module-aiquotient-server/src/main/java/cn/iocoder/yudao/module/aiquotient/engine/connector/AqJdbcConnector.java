package cn.iocoder.yudao.module.aiquotient.engine.connector;

import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceDO;
import cn.iocoder.yudao.module.aiquotient.engine.dialect.AqDialect;
import cn.iocoder.yudao.module.aiquotient.engine.dialect.AqDialectFactory;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AiQuotient JDBC 连接器
 * 管理到外部数据源的连接池（HikariCP）
 */
@Component
@Slf4j
public class AqJdbcConnector {

    /**
     * 数据源连接池缓存：datasourceId → HikariDataSource
     */
    private final Map<Long, HikariDataSource> dataSourceCache = new ConcurrentHashMap<>();

    /**
     * 获取已有连接（通过连接池）
     */
    public Connection getConnection(AqDatasourceDO datasource) {
        HikariDataSource ds = dataSourceCache.computeIfAbsent(datasource.getId(),
                id -> createDataSource(datasource));
        try {
            return ds.getConnection();
        } catch (SQLException e) {
            // 连接池可能已失效，移除后重建
            log.warn("[getConnection] 连接池获取连接失败，尝试重建: datasourceId={}", datasource.getId(), e);
            removeDataSource(datasource.getId());
            HikariDataSource newDs = dataSourceCache.computeIfAbsent(datasource.getId(),
                    id -> createDataSource(datasource));
            try {
                return newDs.getConnection();
            } catch (SQLException ex) {
                throw new RuntimeException("无法获取数据库连接: " + ex.getMessage(), ex);
            }
        }
    }

    /**
     * 获取测试连接（不使用连接池，用于连接测试）
     */
    public Connection getTestConnection(String type, String host, Integer port,
                                         String dbName, String schemaName,
                                         String username, String password,
                                         String extraParams) throws SQLException {
        AqDialect dialect = AqDialectFactory.getDialect(type);
        String jdbcUrl = dialect.buildJdbcUrl(host, port, dbName, schemaName, extraParams);
        try {
            Class.forName(dialect.getDriverClassName());
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC 驱动未找到: " + dialect.getDriverClassName(), e);
        }
        return DriverManager.getConnection(jdbcUrl, username, password);
    }

    /**
     * 移除并关闭数据源连接池
     */
    public void removeDataSource(Long datasourceId) {
        HikariDataSource ds = dataSourceCache.remove(datasourceId);
        if (ds != null && !ds.isClosed()) {
            ds.close();
            log.info("[removeDataSource] 关闭连接池: datasourceId={}", datasourceId);
        }
    }

    /**
     * 释放连接（归还连接池）
     */
    public void releaseConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close(); // HikariCP 的 close 是归还连接池
            } catch (SQLException e) {
                log.warn("[releaseConnection] 释放连接失败", e);
            }
        }
    }

    private HikariDataSource createDataSource(AqDatasourceDO datasource) {
        AqDialect dialect = AqDialectFactory.getDialect(datasource.getType());

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dialect.buildJdbcUrl(
                datasource.getHost(), datasource.getPort(),
                datasource.getDbName(), datasource.getSchemaName(),
                datasource.getExtraParams()));
        config.setUsername(datasource.getUsername());
        config.setPassword(datasource.getPassword());
        config.setDriverClassName(dialect.getDriverClassName());

        // 连接池配置
        config.setPoolName("AQ-Pool-" + datasource.getId());
        config.setMaximumPoolSize(5);      // 每个数据源最多5个连接
        config.setMinimumIdle(1);
        config.setConnectionTimeout(10_000);  // 10秒超时
        config.setIdleTimeout(600_000);       // 10分钟空闲关闭
        config.setMaxLifetime(1_800_000);     // 30分钟最大生命
        config.setValidationTimeout(5_000);
        config.setConnectionTestQuery("SELECT 1");

        // 只读连接（安全保障）
        config.setReadOnly(true);

        log.info("[createDataSource] 创建连接池: datasourceId={}, type={}, host={}:{}",
                datasource.getId(), datasource.getType(), datasource.getHost(), datasource.getPort());

        return new HikariDataSource(config);
    }

    @PreDestroy
    public void destroy() {
        log.info("[destroy] 关闭所有连接池, count={}", dataSourceCache.size());
        dataSourceCache.forEach((id, ds) -> {
            if (!ds.isClosed()) {
                ds.close();
            }
        });
        dataSourceCache.clear();
    }

}
