package cn.iocoder.yudao.module.databi.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * DataBI 筛选操作符枚举
 */
@Getter
@AllArgsConstructor
public enum FilterOperatorEnum implements ArrayValuable<String> {

    EQ("eq", "等于"),
    NE("ne", "不等于"),
    GT("gt", "大于"),
    GTE("gte", "大于等于"),
    LT("lt", "小于"),
    LTE("lte", "小于等于"),
    IN("in", "包含"),
    NOT_IN("not_in", "不包含"),
    LIKE("like", "模糊匹配"),
    NOT_LIKE("not_like", "不模糊匹配"),
    IS_NULL("is_null", "为空"),
    IS_NOT_NULL("is_not_null", "不为空"),
    BETWEEN("between", "区间"),
    ;

    public static final String[] ARRAYS = Arrays.stream(values()).map(FilterOperatorEnum::getType).toArray(String[]::new);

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
