package cn.iocoder.yudao.module.erp.enums.finance;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * ERP 余额方向枚举
 */
@RequiredArgsConstructor
@Getter
public enum ErpBalanceDirectionEnum implements ArrayValuable<Integer> {

    DEBIT(1, "借方"),
    CREDIT(2, "贷方");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(ErpBalanceDirectionEnum::getDirection).toArray(Integer[]::new);

    private final Integer direction;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
