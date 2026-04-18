package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 大屏缩放模式枚举
 */
@Getter
@AllArgsConstructor
public enum ScreenScaleModeEnum implements ArrayValuable<String> {

    FIT("fit", "等比缩放"),
    FILL("fill", "铺满"),
    NONE("none", "原始尺寸"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(ScreenScaleModeEnum::getType).toArray(String[]::new);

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
