package cn.iocoder.yudao.module.infra.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 云盘空间类型枚举
 */
@Getter
@AllArgsConstructor
public enum CloudSpaceTypeEnum {

    PERSONAL(1, "个人空间"),
    DEPARTMENT(2, "部门空间"),
    ENTERPRISE(3, "企业空间");

    private final Integer type;
    private final String name;

}
