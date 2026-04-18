package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 日期粒度枚举
 */
@Getter
@AllArgsConstructor
public enum DateGranularityEnum implements ArrayValuable<Integer> {

    YEAR(1, "年"),
    QUARTER(2, "季度"),
    MONTH(3, "月"),
    WEEK(4, "周"),
    DAY(5, "日"),
    HOUR(6, "小时"),
    MINUTE(7, "分钟"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(DateGranularityEnum::getType).toArray(Integer[]::new);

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
