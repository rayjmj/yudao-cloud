package cn.iocoder.yudao.module.aiquotient.engine.dialect;

import java.util.HashMap;
import java.util.Map;

/**
 * AiQuotient 数据库方言工厂
 */
public class AqDialectFactory {

    private static final Map<String, AqDialect> DIALECT_MAP = new HashMap<>();

    static {
        register(new AqMySqlDialect());
        register(new AqPostgreSqlDialect());
        register(new AqOracleDialect());
        register(new AqClickHouseDialect());
        register(new AqSqlServerDialect());
        // Doris 兼容 MySQL 协议
        DIALECT_MAP.put("doris", new AqMySqlDialect() {
            @Override
            public String getType() {
                return "doris";
            }
        });
        // 达梦兼容 Oracle 协议
        DIALECT_MAP.put("dm", new AqOracleDialect() {
            @Override
            public String getType() {
                return "dm";
            }

            @Override
            public String buildJdbcUrl(String host, Integer port, String dbName, String schemaName, String extraParams) {
                StringBuilder url = new StringBuilder("jdbc:dm://")
                        .append(host).append(":").append(port);
                if (extraParams != null && !extraParams.isEmpty()) {
                    url.append("?").append(extraParams);
                }
                return url.toString();
            }

            @Override
            public String getDriverClassName() {
                return "dm.jdbc.driver.DmDriver";
            }
        });
    }

    private static void register(AqDialect dialect) {
        DIALECT_MAP.put(dialect.getType(), dialect);
    }

    /**
     * 获取方言实例
     *
     * @param type 数据库类型
     * @return 方言实例
     * @throws IllegalArgumentException 不支持的数据库类型
     */
    public static AqDialect getDialect(String type) {
        AqDialect dialect = DIALECT_MAP.get(type);
        if (dialect == null) {
            throw new IllegalArgumentException("不支持的数据库类型: " + type);
        }
        return dialect;
    }

    /**
     * 判断是否支持该数据库类型
     */
    public static boolean isSupported(String type) {
        return DIALECT_MAP.containsKey(type);
    }

}
