package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 数据源类型枚举
 */
@Getter
@AllArgsConstructor
public enum DatasourceTypeEnum implements ArrayValuable<Integer> {

    MYSQL(1, "MySQL"),
    POSTGRESQL(2, "PostgreSQL"),
    ORACLE(3, "Oracle"),
    CLICKHOUSE(4, "ClickHouse"),
    SQLSERVER(5, "SQLServer"),
    DM(6, "达梦"),
    DORIS(7, "Doris"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(DatasourceTypeEnum::getType).toArray(Integer[]::new);

    /**
     * 类型
     */
    private final Integer type;
    /**
     * 名称
     */
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
