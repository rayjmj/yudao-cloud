package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 插件类型枚举
 */
@Getter
@AllArgsConstructor
public enum PluginTypeEnum implements ArrayValuable<String> {

    DATASOURCE("datasource", "数据源插件"),
    CHART("chart", "图表插件"),
    EXPORT("export", "导出插件"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(PluginTypeEnum::getType).toArray(String[]::new);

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
