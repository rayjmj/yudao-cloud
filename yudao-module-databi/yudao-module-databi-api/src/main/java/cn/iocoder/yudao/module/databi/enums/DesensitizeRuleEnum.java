package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 数据脱敏规则枚举
 */
@Getter
@AllArgsConstructor
public enum DesensitizeRuleEnum implements ArrayValuable<String> {

    PHONE("phone", "手机号"),
    IDCARD("idcard", "身份证"),
    EMAIL("email", "电子邮件"),
    BANKCARD("bankcard", "银行卡"),
    CUSTOM("custom", "自定义"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(DesensitizeRuleEnum::getType).toArray(String[]::new);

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
