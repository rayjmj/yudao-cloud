package cn.iocoder.yudao.module.infra.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 云盘分享状态枚举
 */
@Getter
@AllArgsConstructor
public enum CloudShareStatusEnum {

    ACTIVE(1, "正常"),
    EXPIRED(2, "已过期"),
    CANCELLED(3, "已取消");

    private final Integer status;
    private final String name;

}
