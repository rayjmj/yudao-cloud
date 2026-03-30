package cn.iocoder.yudao.module.erp.service.finance.bank.adapter;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 单笔转账请求
 */
@Data
public class BankTransferRequest {

    /** 付款账号 */
    private String payerAccountNo;
    /** 付款户名 */
    private String payerName;
    /** 收款账号 */
    private String payeeAccountNo;
    /** 收款户名 */
    private String payeeName;
    /** 收款开户行 */
    private String payeeBankName;
    /** 收款联行号 */
    private String payeeBankCode;
    /** 转账金额 */
    private BigDecimal amount;
    /** 币种 */
    private String currency;
    /** 用途/附言 */
    private String purpose;
    /** 商户号 */
    private String merchantId;
    /** API 基础地址 */
    private String apiBaseUrl;

}
