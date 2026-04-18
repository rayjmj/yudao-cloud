package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 排序方向枚举
 */
@Getter
@AllArgsConstructor
public enum SortDirectionEnum implements ArrayValuable<Integer> {

    ASC(1, "升序"),
    DESC(2, "降序"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(SortDirectionEnum::getType).toArray(Integer[]::new);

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
