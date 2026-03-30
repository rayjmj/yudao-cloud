package cn.iocoder.yudao.module.erp.service.finance.bank.adapter;

import lombok.Data;

import java.util.List;

/**
 * 批量转账请求
 */
@Data
public class BankBatchTransferRequest {

    /** 付款账号 */
    private String payerAccountNo;
    /** 付款户名 */
    private String payerName;
    /** 商户号 */
    private String merchantId;
    /** API 基础地址 */
    private String apiBaseUrl;
    /** 批量明细 */
    private List<BankTransferRequest> items;

}
