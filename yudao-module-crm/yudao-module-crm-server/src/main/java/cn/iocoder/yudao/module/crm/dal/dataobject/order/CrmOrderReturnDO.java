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
 * CRM 退货管理 DO
 *
 * @author qoder
 */
@TableName("crm_order_return")
@KeySequence("crm_order_return_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmOrderReturnDO extends BaseDO {

    /**
     * 退货ID
     */
    @TableId
    private Long id;
    /**
     * 退货单号
     */
    private String returnNo;
    /**
     * 订单ID
     *
     * 关联 {@link CrmOrderDO#getId()}
     */
    private Long orderId;
    /**
     * 订单编号
     */
    private String orderNo;
    /**
     * 退货渠道
     */
    private String returnChannel;
    /**
     * 单据分类
     */
    private String returnCategory;
    /**
     * 退货日期
     */
    private LocalDate returnDate;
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
     * 退货类型：1-质量问题 2-订单错误 3-客户原因 4-其他
     */
    private Integer returnType;
    /**
     * 退货原因
     */
    private String returnReason;
    /**
     * 退货金额
     */
    private BigDecimal returnAmount;
    /**
     * 单据状态：1-待提交 2-已提交 3-审核中 4-已审核 5-已完成 6-已拒绝
     */
    private Integer status;
    /**
     * 申请人ID
     */
    private Long applyUserId;
    /**
     * 申请人名称
     */
    private String applyUserName;
    /**
     * 申请时间
     */
    private LocalDateTime applyTime;
    /**
     * 审核人ID
     */
    private Long auditUserId;
    /**
     * 审核人名称
     */
    private String auditUserName;
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
    /**
     * 审核备注
     */
    private String auditRemark;
    /**
     * 备注
     */
    private String remark;

}
