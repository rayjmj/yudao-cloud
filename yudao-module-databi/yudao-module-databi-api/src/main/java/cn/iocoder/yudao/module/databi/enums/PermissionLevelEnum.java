package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 权限级别枚举
 */
@Getter
@AllArgsConstructor
public enum PermissionLevelEnum implements ArrayValuable<String> {

    VIEW("view", "查看"),
    EDIT("edit", "编辑"),
    MANAGE("manage", "管理"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(PermissionLevelEnum::getType).toArray(String[]::new);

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
