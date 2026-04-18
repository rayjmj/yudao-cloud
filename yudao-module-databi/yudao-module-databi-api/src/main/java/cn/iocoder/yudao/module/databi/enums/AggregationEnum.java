package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 聚合函数枚举
 */
@Getter
@AllArgsConstructor
public enum AggregationEnum implements ArrayValuable<Integer> {

    SUM(1, "求和"),
    AVG(2, "平均值"),
    COUNT(3, "计数"),
    COUNT_DISTINCT(4, "去重计数"),
    MAX(5, "最大值"),
    MIN(6, "最小值"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(AggregationEnum::getType).toArray(Integer[]::new);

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
