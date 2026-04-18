package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI SQL JOIN 类型枚举
 */
@Getter
@AllArgsConstructor
public enum JoinTypeEnum implements ArrayValuable<String> {

    LEFT("LEFT", "左连接"),
    INNER("INNER", "内连接"),
    RIGHT("RIGHT", "右连接"),
    FULL("FULL", "全连接"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(JoinTypeEnum::getType).toArray(String[]::new);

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
