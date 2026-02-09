package cn.iocoder.yudao.module.infra.enums.job;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 定时任务状态枚举
 */
@Getter
@AllArgsConstructor
public enum JobStatusEnum {

    NORMAL(1, "正常"),
    STOP(2, "暂停");

    private final Integer status;
    private final String name;

}
