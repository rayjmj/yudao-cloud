package cn.iocoder.yudao.module.infra.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 云盘权限目标类型枚举
 */
@Getter
@AllArgsConstructor
public enum CloudPermissionTargetTypeEnum {

    USER(1, "用户"),
    ROLE(2, "角色"),
    DEPARTMENT(3, "部门");

    private final Integer type;
    private final String name;

}
