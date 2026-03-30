package cn.iocoder.yudao.module.erp.service.finance.bank.adapter;

import lombok.Data;

/**
 * 银行账户信息（传递给适配器的参数对象）
 */
@Data
public class BankAccountInfo {

    /** 银行账号 */
    private String accountNo;
    /** 银行户名 */
    private String accountName;
    /** 开户行名称 */
    private String bankName;
    /** 联行号 */
    private String bankBranchCode;
    /** 币种 */
    private String currency;
    /** 商户号/企业客户号 */
    private String merchantId;
    /** API 基础地址 */
    private String apiBaseUrl;

}
