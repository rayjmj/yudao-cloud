package cn.iocoder.yudao.module.infra.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 云盘分享类型枚举
 */
@Getter
@AllArgsConstructor
public enum CloudShareTypeEnum {

    INTERNAL(1, "内部分享"),
    EXTERNAL(2, "外链分享");

    private final Integer type;
    private final String name;

}
