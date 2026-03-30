package cn.iocoder.yudao.module.erp.service.finance.bank.adapter;

import lombok.Data;

/**
 * 转账提交结果
 */
@Data
public class BankTransferResult {

    /** 是否提交成功 */
    private boolean success;
    /** 错误信息 */
    private String errorMessage;
    /** 银行返回的流水号/批次号 */
    private String bankSerialNo;
    /** 转账状态：20-已提交 30-处理中 40-成功 60-失败 */
    private Integer status;

}
