package cn.iocoder.yudao.module.erp.service.finance.bank.adapter;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 银行流水查询结果
 */
@Data
public class BankStatementResult {

    /** 银行流水号 */
    private String bankSerialNo;
    /** 交易日期 */
    private LocalDate transactionDate;
    /** 交易时间 */
    private LocalDateTime transactionTime;
    /** 方向：1-收入 2-支出 */
    private Integer direction;
    /** 交易金额 */
    private BigDecimal amount;
    /** 交易后余额 */
    private BigDecimal balanceAfter;
    /** 对方户名 */
    private String counterpartyName;
    /** 对方账号 */
    private String counterpartyAccount;
    /** 对方开户行 */
    private String counterpartyBank;
    /** 用途/摘要 */
    private String purpose;

}
