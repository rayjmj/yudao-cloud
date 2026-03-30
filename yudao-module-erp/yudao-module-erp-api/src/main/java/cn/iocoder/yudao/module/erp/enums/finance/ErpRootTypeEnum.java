package cn.iocoder.yudao.module.erp.enums.finance;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * ERP 会计科目根类型枚举
 *
 * 遵循中国《企业会计准则》科目分类
 */
@RequiredArgsConstructor
@Getter
public enum ErpRootTypeEnum implements ArrayValuable<Integer> {

    ASSET(1, "资产"),
    LIABILITY(2, "负债"),
    COMMON(3, "共同"),
    EQUITY(4, "权益"),
    COST(5, "成本"),
    PROFIT_LOSS(6, "损益");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(ErpRootTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
