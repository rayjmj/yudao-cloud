package cn.iocoder.yudao.module.erp.service.finance.bank.adapter;

import lombok.Data;

/**
 * 转账状态查询结果
 */
@Data
public class BankTransferStatusResult {

    /** 是否查询成功 */
    private boolean success;
    /** 错误信息 */
    private String errorMessage;
    /** 转账状态：30-处理中 40-成功 50-部分成功 60-失败 */
    private Integer status;
    /** 失败原因 */
    private String failReason;

}
