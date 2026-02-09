package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * CRM 退货产品明细 DO
 *
 * @author qoder
 */
@TableName("crm_order_return_product")
@KeySequence("crm_order_return_product_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmOrderReturnProductDO extends BaseDO {

    /**
     * 明细ID
     */
    @TableId
    private Long id;
    /**
     * 退货ID
     *
     * 关联 {@link CrmOrderReturnDO#getId()}
     */
    private Long returnId;
    /**
     * 订单产品明细ID
     *
     * 关联 {@link CrmOrderProductDO#getId()}
     */
    private Long orderProductId;
    /**
     * 产品ID
     */
    private Long productId;
    /**
     * 产品名称
     */
    private String productName;
    /**
     * 产品编号
     */
    private String productNo;
    /**
     * 规格型号
     */
    private String specModel;
    /**
     * 退货数量
     */
    private Integer returnCount;
    /**
     * 退货单价
     */
    private BigDecimal returnPrice;
    /**
     * 退货总价
     */
    private BigDecimal returnTotalPrice;

}
