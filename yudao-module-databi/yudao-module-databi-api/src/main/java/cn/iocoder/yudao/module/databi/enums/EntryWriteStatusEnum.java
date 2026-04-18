package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 填报写入状态枚举
 */
@Getter
@AllArgsConstructor
public enum EntryWriteStatusEnum implements ArrayValuable<Integer> {

    PENDING(0, "待写入"),
    SUCCESS(1, "已写入"),
    FAILED(2, "写入失败"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(EntryWriteStatusEnum::getType).toArray(Integer[]::new);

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
