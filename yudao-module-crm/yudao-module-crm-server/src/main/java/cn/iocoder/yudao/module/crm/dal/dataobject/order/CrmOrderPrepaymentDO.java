package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CRM 预付款管理 DO
 *
 * @author qoder
 */
@TableName("crm_order_prepayment")
@KeySequence("crm_order_prepayment_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmOrderPrepaymentDO extends BaseDO {

    /**
     * 预付款ID
     */
    @TableId
    private Long id;
    /**
     * 预付款单号
     */
    private String paymentNo;
    /**
     * 客户ID
     *
     * 关联 {@link CrmCustomerDO#getId()}
     */
    private Long customerId;
    /**
     * 客户名称
     */
    private String customerName;
    /**
     * 单据金额类型：1-预付款 2-镜片款
     */
    private Integer paymentType;
    /**
     * 单据金额
     */
    private BigDecimal paymentAmount;
    /**
     * 预留前金额
     */
    private BigDecimal advanceAmount;
    /**
     * 预留余额
     */
    private BigDecimal remainingAmount;
    /**
     * 支付方式：1-银行转账 2-支付宝 3-微信 4-现金 5-其他
     */
    private Integer paymentMethod;
    /**
     * 付款日期
     */
    private LocalDate paymentDate;
    /**
     * 支付截图(多个用逗号分隔)
     */
    private String paymentImages;
    /**
     * 单据状态：1-待确认 2-已确认 3-已使用 4-已退款
     */
    private Integer status;
    /**
     * 已使用金额
     */
    private BigDecimal usedAmount;
    /**
     * 余额
     */
    private BigDecimal balanceAmount;
    /**
     * 确认人ID
     */
    private Long confirmUserId;
    /**
     * 确认人名称
     */
    private String confirmUserName;
    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;
    /**
     * 备注
     */
    private String remark;

}
