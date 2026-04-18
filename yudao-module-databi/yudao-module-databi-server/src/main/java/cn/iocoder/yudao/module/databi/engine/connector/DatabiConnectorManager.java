package cn.iocoder.yudao.module.databi.engine.connector;

import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;
import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialectFactory;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.concurrent.ConcurrentHashMap;

/**
 * DataBI 数据源连接池管理器
 * <p>
 * 按数据源 ID 缓存 HikariCP 连接池，懒加载 + 线程安全
 */
@Component
@Slf4j
public class DatabiConnectorManager {

    private final ConcurrentHashMap<Long, HikariDataSource> pools = new ConcurrentHashMap<>();
    private final SshTunnelManager sshTunnelManager;

    public DatabiConnectorManager(SshTunnelManager sshTunnelManager) {
        this.sshTunnelManager = sshTunnelManager;
    }

    /**
     * 获取数据源对应的连接池（懒加载）
     */
    public DataSource getDataSource(DatasourceDO ds) {
        return pools.computeIfAbsent(ds.getId(), id -> createPool(ds));
    }

    /**
     * 获取数据源对应的方言
     */
    public DatabiDialect getDialect(DatasourceDO ds) {
        return DatabiDialectFactory.getDialect(ds.getType());
    }

    private HikariDataSource createPool(DatasourceDO ds) {
        DatabiDialect dialect = DatabiDialectFactory.getDialect(ds.getType());

        String host = ds.getHost();
        int port = ds.getPort();

        // SSH 隧道支持
        if (Boolean.TRUE.equals(ds.getSshEnabled())) {
            int localPort = sshTunnelManager.openTunnel(ds);
            host = "127.0.0.1";
            port = localPort;
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dialect.buildJdbcUrl(host, port, ds.getDbName(), ds.getExtraParams()));
        config.setDriverClassName(dialect.driverClassName());
        config.setUsername(ds.getUsername());
        config.setPassword(ds.getPassword()); // TODO: decrypt
        config.setMinimumIdle(ds.getPoolMin() != null ? ds.getPoolMin() : 1);
        config.setMaximumPoolSize(ds.getPoolMax() != null ? ds.getPoolMax() : 10);
        config.setReadOnly(true); // BI 查询强制只读
        config.setConnectionTimeout(30_000);
        config.setIdleTimeout(600_000);
        config.setMaxLifetime(1_800_000);
        config.setPoolName("databi-pool-" + ds.getId());
        config.setConnectionTestQuery(dialect.testConnectionSql());

        log.info("[DataBI] Creating connection pool for datasource id={}, name={}, type={}",
                ds.getId(), ds.getName(), ds.getType());
        return new HikariDataSource(config);
    }

    /**
     * 驱逐指定数据源的连接池（数据源更新/删除时调用）
     */
    public void evict(Long datasourceId) {
        HikariDataSource pool = pools.remove(datasourceId);
        if (pool != null && !pool.isClosed()) {
            pool.close();
            log.info("[DataBI] Closed connection pool for datasource id={}", datasourceId);
        }
        sshTunnelManager.closeTunnel(datasourceId);
    }

    /**
     * 销毁全部连接池（应用关闭时）
     */
    @PreDestroy
    public void destroy() {
        log.info("[DataBI] Destroying all connection pools, count={}", pools.size());
        pools.forEach((id, pool) -> {
            if (!pool.isClosed()) {
                pool.close();
            }
        });
        pools.clear();
        sshTunnelManager.closeAll();
    }

}
