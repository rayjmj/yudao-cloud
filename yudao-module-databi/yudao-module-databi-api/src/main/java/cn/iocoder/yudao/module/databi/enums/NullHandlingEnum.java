package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 图表空值处理枚举
 */
@Getter
@AllArgsConstructor
public enum NullHandlingEnum implements ArrayValuable<String> {

    SKIP("skip", "跳过"),
    ZERO("zero", "零值填充"),
    CONNECT("connect", "连线"),
    DASH("dash", "虚线"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(NullHandlingEnum::getType).toArray(String[]::new);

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
