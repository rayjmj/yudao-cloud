package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ERP 银行流水 DO
 */
@TableName("erp_bank_statement")
@KeySequence("erp_bank_statement_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpBankStatementDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 关联银行账户编号
     */
    private Long bankAccountId;
    /**
     * 交易日期
     */
    private LocalDate transactionDate;
    /**
     * 交易时间
     */
    private LocalDateTime transactionTime;
    /**
     * 银行流水号
     */
    private String bankSerialNo;
    /**
     * 方向：1-收入 2-支出
     */
    private Integer direction;
    /**
     * 交易金额
     */
    private BigDecimal amount;
    /**
     * 交易后余额
     */
    private BigDecimal balanceAfter;
    /**
     * 对方户名
     */
    private String counterpartyName;
    /**
     * 对方账号
     */
    private String counterpartyAccount;
    /**
     * 对方开户行
     */
    private String counterpartyBank;
    /**
     * 用途/摘要
     */
    private String purpose;
    /**
     * 对账状态：0-未对账 1-已对账 2-异常
     */
    private Integer reconcileStatus;
    /**
     * 匹配的业务类型
     */
    private String reconcileVoucherType;
    /**
     * 匹配的业务 ID
     */
    private Long reconcileVoucherId;
    /**
     * 对账时间
     */
    private LocalDateTime reconcileTime;
    /**
     * 备注
     */
    private String remark;

}
