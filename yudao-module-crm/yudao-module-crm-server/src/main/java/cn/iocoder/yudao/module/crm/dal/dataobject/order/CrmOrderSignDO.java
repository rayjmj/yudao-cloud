package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CRM 订单签收 DO
 *
 * @author qoder
 */
@TableName("crm_order_sign")
@KeySequence("crm_order_sign_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmOrderSignDO extends BaseDO {

    /**
     * 签收ID
     */
    @TableId
    private Long id;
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
     * 出库单号
     */
    private String outboundNo;
    /**
     * 物流单号
     */
    private String logisticsNo;
    /**
     * 发货日期
     */
    private LocalDate signDate;
    /**
     * 联系人
     */
    private String contactName;
    /**
     * 联系电话
     */
    private String contactMobile;
    /**
     * 收货地址
     */
    private String deliveryAddress;
    /**
     * 签收状态：1-待签收 2-已签收 3-已拒收
     */
    private Integer signStatus;
    /**
     * 签收人ID
     */
    private Long signUserId;
    /**
     * 签收人名称
     */
    private String signUserName;
    /**
     * 签收时间
     */
    private LocalDateTime signTime;
    /**
     * 签收图片(多个用逗号分隔)
     */
    private String signImages;
    /**
     * 签收备注
     */
    private String signRemark;

}
