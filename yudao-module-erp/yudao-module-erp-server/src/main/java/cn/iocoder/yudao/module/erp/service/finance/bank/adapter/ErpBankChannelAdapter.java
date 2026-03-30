package cn.iocoder.yudao.module.erp.service.finance.bank.adapter;

import java.time.LocalDate;
import java.util.List;

/**
 * 银企直连适配器接口
 *
 * 各银行实现此接口，提供统一的银企直连能力。
 */
public interface ErpBankChannelAdapter {

    /**
     * 查询账户余额
     */
    BankBalanceResult queryBalance(BankAccountInfo account);

    /**
     * 查询交易明细（银行流水）
     */
    List<BankStatementResult> queryStatements(BankAccountInfo account, LocalDate startDate, LocalDate endDate);

    /**
     * 发起单笔转账
     */
    BankTransferResult submitTransfer(BankTransferRequest request);

    /**
     * 发起批量转账
     */
    BankTransferResult submitBatchTransfer(BankBatchTransferRequest request);

    /**
     * 查询转账状态
     */
    BankTransferStatusResult queryTransferStatus(String bankSerialNo);

    /**
     * 下载电子回单
     *
     * @return 回单文件字节数组，如不支持返回 null
     */
    byte[] downloadReceipt(String bankSerialNo);

    /**
     * 获取此适配器支持的银行编码
     */
    String getBankCode();

}
