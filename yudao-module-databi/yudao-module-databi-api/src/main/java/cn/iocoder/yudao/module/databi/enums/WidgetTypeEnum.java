package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 仪表盘组件类型枚举
 */
@Getter
@AllArgsConstructor
public enum WidgetTypeEnum implements ArrayValuable<String> {

    CHART("chart", "图表"),
    FILTER("filter", "筛选器"),
    TEXT("text", "文本"),
    IMAGE("image", "图片"),
    TAB("tab", "标签页"),
    VIDEO("video", "视频"),
    IFRAME("iframe", "嵌入"),
    DECORATION("decoration", "装饰"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(WidgetTypeEnum::getType).toArray(String[]::new);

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
