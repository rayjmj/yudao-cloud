package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 权限授予类型枚举
 */
@Getter
@AllArgsConstructor
public enum GrantTypeEnum implements ArrayValuable<String> {

    USER("user", "用户"),
    ROLE("role", "角色"),
    DEPT("dept", "部门"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(GrantTypeEnum::getType).toArray(String[]::new);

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
