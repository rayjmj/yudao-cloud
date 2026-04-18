package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 数据集类型枚举
 */
@Getter
@AllArgsConstructor
public enum DatasetTypeEnum implements ArrayValuable<Integer> {

    SQL(1, "SQL数据集"),
    EXCEL(2, "Excel数据集"),
    API(3, "API数据集"),
    JOIN(4, "多表关联数据集"),
    CROSS_SOURCE(5, "跨源数据集"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(DatasetTypeEnum::getType).toArray(Integer[]::new);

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
