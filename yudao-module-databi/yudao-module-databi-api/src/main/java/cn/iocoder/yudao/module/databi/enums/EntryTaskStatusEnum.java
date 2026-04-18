package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 填报任务状态枚举
 */
@Getter
@AllArgsConstructor
public enum EntryTaskStatusEnum implements ArrayValuable<Integer> {

    IN_PROGRESS(0, "进行中"),
    EXPIRED(1, "已截止"),
    COMPLETED(2, "已完成"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(EntryTaskStatusEnum::getType).toArray(Integer[]::new);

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
