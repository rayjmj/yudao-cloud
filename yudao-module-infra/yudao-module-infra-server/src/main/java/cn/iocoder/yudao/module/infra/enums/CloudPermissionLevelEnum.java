package cn.iocoder.yudao.module.infra.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 云盘权限级别枚举
 */
@Getter
@AllArgsConstructor
public enum CloudPermissionLevelEnum {

    VIEW(1, "仅查看"),
    UPLOAD(2, "可上传"),
    EDIT(3, "可编辑"),
    MANAGE(4, "可管理");

    private final Integer level;
    private final String name;

}
