package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 字段角色枚举（维度/指标）
 */
@Getter
@AllArgsConstructor
public enum FieldRoleEnum implements ArrayValuable<Integer> {

    DIMENSION(1, "维度"),
    METRIC(2, "指标"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(FieldRoleEnum::getType).toArray(Integer[]::new);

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
