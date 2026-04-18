package cn.iocoder.yudao.module.databi.engine.entry;

import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryFormDO;
import cn.iocoder.yudao.module.databi.engine.connector.DatabiConnectorManager;
import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;
import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialectFactory;
import cn.iocoder.yudao.module.databi.engine.executor.DatabiSqlValidator;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * DataBI 数据填报执行器
 * <p>
 * 将填报表单提交的数据写回到目标数据源。
 * 使用独立的非只读连接池执行写操作，与 BI 查询的只读连接池隔离。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class EntryFormExecutor {

    /**
     * 占位符正则: #{fieldName}
     */
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("#\\{(\\w+)}");

    private final DatabiSqlValidator sqlValidator;

    /**
     * 写操作专用连接池缓存（非只读）
     */
    private final ConcurrentHashMap<Long, HikariDataSource> writePools = new ConcurrentHashMap<>();

    public EntryFormExecutor(DatabiSqlValidator sqlValidator) {
        this.sqlValidator = sqlValidator;
    }

    /**
     * 执行数据填报写回
     *
     * @param form       填报表单配置
     * @param datasource 目标数据源
     * @param submitData 表单提交数据: fieldName → value
     */
    public void execute(EntryFormDO form, DatasourceDO datasource, Map<String, Object> submitData) {
        String sqlTemplate = form.getSubmitSqlTemplate();
        if (sqlTemplate == null || sqlTemplate.isBlank()) {
            throw new IllegalArgumentException("填报 SQL 模板为空");
        }

        // 1. 安全校验：仅允许 INSERT / UPDATE
        sqlValidator.validateEntryWrite(sqlTemplate);

        // 2. 替换占位符，构建实际 SQL
        String sql = replacePlaceholders(sqlTemplate, submitData);

        // 3. 再次校验替换后的 SQL
        sqlValidator.validateEntryWrite(sql);

        // 4. 获取写操作连接池并执行
        HikariDataSource writePool = getWriteDataSource(datasource);
        long startTime = System.currentTimeMillis();

        try (Connection conn = writePool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setQueryTimeout(60); // 1 分钟超时

            int affectedRows = stmt.executeUpdate();
            long elapsed = System.currentTimeMillis() - startTime;

            log.info("[DataBI] 填报数据写回成功: formId={}, datasourceId={}, affectedRows={}, elapsed={}ms",
                    form.getId(), datasource.getId(), affectedRows, elapsed);

        } catch (SQLException e) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("[DataBI] 填报数据写回失败: formId={}, datasourceId={}, elapsed={}ms, error={}",
                    form.getId(), datasource.getId(), elapsed, e.getMessage(), e);
            throw new RuntimeException("填报数据写回目标表失败: " + e.getMessage(), e);
        }
    }

    /**
     * 替换 SQL 模板中的占位符 #{fieldName} 为实际值
     * <p>
     * 对字符串值自动添加引号和转义；对数值类型直接拼接。
     */
    private String replacePlaceholders(String sqlTemplate, Map<String, Object> submitData) {
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(sqlTemplate);
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String fieldName = matcher.group(1);
            Object value = submitData.get(fieldName);

            String replacement;
            if (value == null) {
                replacement = "NULL";
            } else if (value instanceof Number) {
                replacement = value.toString();
            } else if (value instanceof Boolean) {
                replacement = (Boolean) value ? "1" : "0";
            } else {
                // 字符串类型：转义单引号，防注入
                String strValue = value.toString().replace("'", "''");
                replacement = "'" + strValue + "'";
            }

            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * 获取或创建写操作专用连接池（非只读）
     */
    private HikariDataSource getWriteDataSource(DatasourceDO ds) {
        return writePools.computeIfAbsent(ds.getId(), id -> createWritePool(ds));
    }

    /**
     * 创建非只读的 HikariCP 连接池
     */
    private HikariDataSource createWritePool(DatasourceDO ds) {
        DatabiDialect dialect = DatabiDialectFactory.getDialect(ds.getType());

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dialect.buildJdbcUrl(ds.getHost(), ds.getPort(), ds.getDbName(), ds.getExtraParams()));
        config.setDriverClassName(dialect.driverClassName());
        config.setUsername(ds.getUsername());
        config.setPassword(ds.getPassword());
        config.setMinimumIdle(1);
        config.setMaximumPoolSize(5); // 写操作连接池较小
        config.setReadOnly(false); // 非只读
        config.setConnectionTimeout(30_000);
        config.setIdleTimeout(300_000);
        config.setMaxLifetime(900_000);
        config.setPoolName("databi-write-pool-" + ds.getId());
        config.setConnectionTestQuery(dialect.testConnectionSql());

        log.info("[DataBI] 创建填报写操作连接池: datasourceId={}, name={}", ds.getId(), ds.getName());
        return new HikariDataSource(config);
    }

    /**
     * 驱逐指定数据源的写连接池
     */
    public void evictWritePool(Long datasourceId) {
        HikariDataSource pool = writePools.remove(datasourceId);
        if (pool != null && !pool.isClosed()) {
            pool.close();
            log.info("[DataBI] 关闭填报写连接池: datasourceId={}", datasourceId);
        }
    }

}
