package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * ERP 发票核销 DO
 */
@TableName("erp_invoice_match")
@KeySequence("erp_invoice_match_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpInvoiceMatchDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 发票ID
     */
    private Long invoiceId;

    /**
     * 业务单据ID
     */
    private Long bizId;

    /**
     * 业务类型：1-销售订单 2-采购订单 3-收款单 4-付款单
     */
    private Integer bizType;

    /**
     * 核销金额
     */
    private BigDecimal matchAmount;

    /**
     * 备注
     */
    private String remark;
}
