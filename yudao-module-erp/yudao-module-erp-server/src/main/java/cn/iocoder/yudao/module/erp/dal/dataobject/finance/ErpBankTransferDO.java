package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ERP 银行转账指令 DO
 */
@TableName("erp_bank_transfer")
@KeySequence("erp_bank_transfer_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpBankTransferDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 指令编号
     */
    private String no;
    /**
     * 银行渠道编号
     */
    private Long channelId;
    /**
     * 付款银行账户编号
     */
    private Long bankAccountId;
    /**
     * 转账类型：1-对公转账 2-对私转账 3-工资代发
     */
    private Integer transferType;
    /**
     * 合计金额
     */
    private BigDecimal totalAmount;
    /**
     * 合计笔数
     */
    private Integer totalCount;
    /**
     * 状态：10-待提交 20-已提交 30-银行处理中 40-成功 50-部分成功 60-失败
     */
    private Integer status;
    /**
     * 银行返回的流水号/批次号
     */
    private String bankSerialNo;
    /**
     * 提交时间
     */
    private LocalDateTime submitTime;
    /**
     * 完成时间
     */
    private LocalDateTime finishTime;
    /**
     * 失败原因
     */
    private String failReason;
    /**
     * 关联业务类型
     */
    private String voucherType;
    /**
     * 关联业务 ID
     */
    private Long voucherId;
    /**
     * 备注
     */
    private String remark;

}
