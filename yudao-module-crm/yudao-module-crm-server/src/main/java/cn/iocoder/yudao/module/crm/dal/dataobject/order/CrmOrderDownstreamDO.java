package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CRM 下游订单处理 DO
 *
 * @author qoder
 */
@TableName("crm_order_downstream")
@KeySequence("crm_order_downstream_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmOrderDownstreamDO extends BaseDO {

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 原订单ID
     *
     * 关联 {@link CrmOrderDO#getId()}
     */
    private Long orderId;
    /**
     * 原订单编号
     */
    private String orderNo;
    /**
     * 提交交板状态：1-未提交交板 2-已提交交板
     */
    private Integer downstreamStatus;
    /**
     * 账户/下游客户
     */
    private String downstreamCustomer;
    /**
     * 订单类型
     */
    private String orderType;
    /**
     * 订单日期
     */
    private LocalDateTime orderDate;
    /**
     * 商品编码
     */
    private String productNo;
    /**
     * 商品名称
     */
    private String productName;
    /**
     * 出单率
     */
    private BigDecimal outRate;
    /**
     * 处理人ID
     */
    private Long processUserId;
    /**
     * 处理人名称
     */
    private String processUserName;
    /**
     * 处理时间
     */
    private LocalDateTime processTime;
    /**
     * 备注
     */
    private String remark;

}
