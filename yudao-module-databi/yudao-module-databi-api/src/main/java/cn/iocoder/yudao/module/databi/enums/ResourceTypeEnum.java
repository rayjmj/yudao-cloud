package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 资源类型枚举（用于权限/分享/收藏）
 */
@Getter
@AllArgsConstructor
public enum ResourceTypeEnum implements ArrayValuable<Integer> {

    DATASOURCE(1, "数据源"),
    DATASET(2, "数据集"),
    CHART(3, "图表"),
    DASHBOARD(4, "仪表盘"),
    SCREEN(5, "数据大屏"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(ResourceTypeEnum::getType).toArray(Integer[]::new);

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
