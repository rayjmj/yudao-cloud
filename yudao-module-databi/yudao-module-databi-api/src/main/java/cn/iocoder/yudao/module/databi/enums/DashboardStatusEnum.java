package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 仪表盘/大屏发布状态枚举
 */
@Getter
@AllArgsConstructor
public enum DashboardStatusEnum implements ArrayValuable<String> {

    DRAFT("draft", "草稿"),
    PUBLISHED("published", "已发布"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(DashboardStatusEnum::getType).toArray(String[]::new);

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
