package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.contact.CrmContactDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CRM 订单 DO
 *
 * @author qoder
 */
@TableName("crm_order")
@KeySequence("crm_order_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmOrderDO extends BaseDO {

    /**
     * 订单ID
     */
    @TableId
    private Long id;
    /**
     * 订单编号
     */
    private String no;
    /**
     * 订单类型：1-普通订单 2-RGP订单 3-Z Night订单
     */
    private Integer type;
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
     * 联系人ID
     *
     * 关联 {@link CrmContactDO#getId()}
     */
    private Long contactId;
    /**
     * 联系人姓名
     */
    private String contactName;
    /**
     * 联系电话
     */
    private String contactMobile;
    /**
     * 负责人ID
     *
     * 关联 AdminUserDO 的 id 字段
     */
    private Long ownerUserId;
    /**
     * 负责人名称
     */
    private String ownerUserName;
    /**
     * 所属部门
     */
    private String ownerUserDeptName;
    /**
     * 下单日期
     */
    private LocalDateTime orderDate;
    /**
     * 交货日期
     */
    private LocalDateTime deliveryDate;
    /**
     * 收货地址
     */
    private String deliveryAddress;
    /**
     * 订单状态：1-已保存 2-已提交 3-待签收 4-已签收 5-退货中 6-已退货 7-已取消
     */
    private Integer status;
    /**
     * 产品总金额
     */
    private BigDecimal totalProductPrice;
    /**
     * 整单折扣(%)
     */
    private BigDecimal discountPercent;
    /**
     * 订单总金额
     */
    private BigDecimal totalPrice;
    /**
     * 已付金额
     */
    private BigDecimal paidAmount;
    /**
     * 未付金额
     */
    private BigDecimal unpaidAmount;
    /**
     * 物流单号
     */
    private String logisticsNo;
    /**
     * 物流公司
     */
    private String logisticsCompany;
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
     * 备注
     */
    private String remark;

}
