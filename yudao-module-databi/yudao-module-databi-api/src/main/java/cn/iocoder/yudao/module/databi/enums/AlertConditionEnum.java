package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 告警条件操作符枚举
 */
@Getter
@AllArgsConstructor
public enum AlertConditionEnum implements ArrayValuable<String> {

    GT("gt", "大于"),
    LT("lt", "小于"),
    GTE("gte", "大于等于"),
    LTE("lte", "小于等于"),
    EQ("eq", "等于"),
    NE("ne", "不等于"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(AlertConditionEnum::getType).toArray(String[]::new);

    /**
     * 类型
     */
    private final String type;
    /**
     * 名称
     */
    private final String name;

    @Override
    public String[] array() {
        return ARRAYS;
    }

}
