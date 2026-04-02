package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ERP 发票 DO
 */
@TableName("erp_invoice")
@KeySequence("erp_invoice_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpInvoiceDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 发票号
     */
    private String invoiceNo;

    /**
     * 发票类型：1-销售发票 2-采购发票 3-费用发票
     */
    private Integer invoiceType;

    /**
     * 发票代码
     */
    private String invoiceCode;

    /**
     * 发票号码
     */
    private String invoiceNumber;

    /**
     * 开票日期
     */
    private LocalDateTime invoiceDate;

    /**
     * 购方名称
     */
    private String buyerName;

    /**
     * 购方税号
     */
    private String buyerTaxNo;

    /**
     * 销方名称
     */
    private String sellerName;

    /**
     * 销方税号
     */
    private String sellerTaxNo;

    /**
     * 价税合计
     */
    private BigDecimal totalAmount;

    /**
     * 不含税金额
     */
    private BigDecimal taxExclusiveAmount;

    /**
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 税率
     */
    private BigDecimal taxRate;

    /**
     * 关联业务单据ID（订单/采购单/费用单）
     */
    private Long bizId;

    /**
     * 业务类型：1-销售订单 2-采购订单 3-费用报销
     */
    private Integer bizType;

    /**
     * 状态：0-待认证 10-已认证 20-已核销 30-已作废
     */
    private Integer status;

    /**
     * 认证日期
     */
    private LocalDateTime verifyDate;

    /**
     * 发票文件URL
     */
    private String fileUrl;

    /**
     * 备注
     */
    private String remark;
}
