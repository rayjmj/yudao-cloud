package cn.iocoder.yudao.module.erp.service.finance.bank.adapter;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 银行余额查询结果
 */
@Data
public class BankBalanceResult {

    /** 是否成功 */
    private boolean success;
    /** 错误信息 */
    private String errorMessage;
    /** 可用余额 */
    private BigDecimal availableBalance;
    /** 账面余额 */
    private BigDecimal bookBalance;
    /** 币种 */
    private String currency;

}
