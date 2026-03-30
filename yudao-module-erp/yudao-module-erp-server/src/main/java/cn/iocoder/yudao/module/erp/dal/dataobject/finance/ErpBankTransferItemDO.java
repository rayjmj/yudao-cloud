package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * ERP 银行转账指令明细 DO
 */
@TableName("erp_bank_transfer_item")
@KeySequence("erp_bank_transfer_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpBankTransferItemDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 转账指令编号
     */
    private Long transferId;
    /**
     * 收款账号
     */
    private String payeeAccountNo;
    /**
     * 收款户名
     */
    private String payeeName;
    /**
     * 收款开户行
     */
    private String payeeBankName;
    /**
     * 收款联行号
     */
    private String payeeBankCode;
    /**
     * 转账金额
     */
    private BigDecimal amount;
    /**
     * 币种
     */
    private String currency;
    /**
     * 用途/附言
     */
    private String purpose;
    /**
     * 状态：10-待处理 40-成功 60-失败
     */
    private Integer status;
    /**
     * 单笔银行流水号
     */
    private String bankSerialNo;
    /**
     * 失败原因
     */
    private String failReason;
    /**
     * 排序
     */
    private Integer sort;

}
