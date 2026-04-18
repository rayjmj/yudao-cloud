package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 报表推送渠道枚举
 */
@Getter
@AllArgsConstructor
public enum ReportChannelEnum implements ArrayValuable<String> {

    EMAIL("email", "邮件"),
    DINGTALK("dingtalk", "钉钉"),
    WECOM("wecom", "企业微信"),
    FEISHU("feishu", "飞书"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(ReportChannelEnum::getType).toArray(String[]::new);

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
