package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 字段数据类型枚举
 */
@Getter
@AllArgsConstructor
public enum FieldTypeEnum implements ArrayValuable<Integer> {

    STRING(1, "字符串"),
    NUMBER(2, "数值"),
    DATE(3, "日期"),
    DATETIME(4, "日期时间"),
    BOOLEAN(5, "布尔"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(FieldTypeEnum::getType).toArray(Integer[]::new);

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
