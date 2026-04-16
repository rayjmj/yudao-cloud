package cn.iocoder.yudao.module.aiquotient.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * AiQuotient 数据源类型枚举
 */
@Getter
@AllArgsConstructor
public enum AqDatasourceTypeEnum implements ArrayValuable<String> {

    MYSQL("mysql", "MySQL", "com.mysql.cj.jdbc.Driver"),
    POSTGRESQL("postgresql", "PostgreSQL", "org.postgresql.Driver"),
    ORACLE("oracle", "Oracle", "oracle.jdbc.OracleDriver"),
    CLICKHOUSE("clickhouse", "ClickHouse", "com.clickhouse.jdbc.ClickHouseDriver"),
    SQL_SERVER("sqlserver", "SQL Server", "com.microsoft.sqlserver.jdbc.SQLServerDriver"),
    DM("dm", "达梦", "dm.jdbc.driver.DmDriver"),
    DORIS("doris", "Doris", "com.mysql.cj.jdbc.Driver"), // Doris 兼容 MySQL 协议
    ;

    /**
     * 类型标识
     */
    private final String type;
    /**
     * 类型名称
     */
    private final String name;
    /**
     * JDBC 驱动类名
     */
    private final String driverClassName;

    public static final String[] ARRAYS = Arrays.stream(values()).map(AqDatasourceTypeEnum::getType).toArray(String[]::new);

    @Override
    public String[] array() {
        return ARRAYS;
    }

    public static AqDatasourceTypeEnum getByType(String type) {
        return Arrays.stream(values())
                .filter(e -> e.getType().equals(type))
                .findFirst()
                .orElse(null);
    }

}
