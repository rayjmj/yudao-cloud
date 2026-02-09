package cn.iocoder.yudao.module.infra.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 云盘资源类型枚举
 */
@Getter
@AllArgsConstructor
public enum CloudResourceTypeEnum {

    FILE(1, "文件"),
    FOLDER(2, "文件夹");

    private final Integer type;
    private final String name;

}
