package cn.iocoder.yudao.module.databi.engine.dialect;

import cn.iocoder.yudao.module.databi.engine.dialect.impl.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * DataBI 方言工厂 — 根据数据源类型返回对应的方言实现
 */
public class DatabiDialectFactory {

    private static final ConcurrentHashMap<String, DatabiDialect> CACHE = new ConcurrentHashMap<>();

    /**
     * 获取数据库方言
     *
     * @param type 数据源类型，对应 DatasourceTypeEnum 的 name 小写，如 mysql / postgresql / oracle 等
     * @return 方言实例
     * @throws IllegalArgumentException 不支持的数据源类型
     */
    public static DatabiDialect getDialect(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("数据源类型不能为空");
        }
        return CACHE.computeIfAbsent(type.toLowerCase().trim(), DatabiDialectFactory::createDialect);
    }

    private static DatabiDialect createDialect(String type) {
        return switch (type) {
            case "mysql" -> new MySqlDialect();
            case "postgresql" -> new PostgreSqlDialect();
            case "oracle" -> new OracleDialect();
            case "clickhouse" -> new ClickHouseDialect();
            case "sqlserver" -> new SqlServerDialect();
            case "dm" -> new DmDialect();
            case "doris" -> new DorisDialect();
            default -> throw new IllegalArgumentException("不支持的数据源类型: " + type);
        };
    }

}
