package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ERP 开票申请 DO
 */
@TableName("erp_invoice_apply")
@KeySequence("erp_invoice_apply_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpInvoiceApplyDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 申请单号
     */
    private String applyNo;

    /**
     * 申请类型：1-销售开票 2-采购索票
     */
    private Integer applyType;

    /**
     * 关联订单ID
     */
    private Long orderId;

    /**
     * 客户/供应商ID
     */
    private Long partnerId;

    /**
     * 申请金额
     */
    private BigDecimal applyAmount;

    /**
     * 发票抬头
     */
    private String invoiceTitle;

    /**
     * 税号
     */
    private String taxNo;

    /**
     * 申请日期
     */
    private LocalDateTime applyDate;

    /**
     * 状态：0-待审核 10-已审核 20-已开票 30-已拒绝
     */
    private Integer status;

    /**
     * 审核人
     */
    private Long auditorId;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 发票ID
     */
    private Long invoiceId;

    /**
     * 备注
     */
    private String remark;
}
