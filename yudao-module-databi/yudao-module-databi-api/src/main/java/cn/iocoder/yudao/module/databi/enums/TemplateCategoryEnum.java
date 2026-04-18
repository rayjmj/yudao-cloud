package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 模板分类枚举
 */
@Getter
@AllArgsConstructor
public enum TemplateCategoryEnum implements ArrayValuable<String> {

    DASHBOARD("dashboard", "仪表盘"),
    SCREEN("screen", "大屏"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(TemplateCategoryEnum::getType).toArray(String[]::new);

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
