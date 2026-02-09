package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * CRM 采购出库 DO
 *
 * @author qoder
 */
@TableName("crm_purchase_outbound")
@KeySequence("crm_purchase_outbound_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmPurchaseOutboundDO extends BaseDO {

    /**
     * 出库ID
     */
    @TableId
    private Long id;
    /**
     * 单据编号
     */
    private String outboundNo;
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
     * 出库渠道ID
     */
    private Long channelId;
    /**
     * 出库渠道名称
     */
    private String channelName;
    /**
     * 出库来源名称
     */
    private String outboundSource;
    /**
     * 出库类型：1-订单出库 2-调拨出库 3-盘亏出库 4-其他
     */
    private Integer outboundType;
    /**
     * 出库日期
     */
    private LocalDate outboundDate;
    /**
     * 产品ID
     */
    private Long productId;
    /**
     * 商品名称
     */
    private String productName;
    /**
     * 商品编码
     */
    private String productNo;
    /**
     * 规格型号
     */
    private String specModel;
    /**
     * 出库数量
     */
    private Integer totalQuantity;
    /**
     * 计量单位
     */
    private String productUnit;
    /**
     * 在库量
     */
    private Integer stockQuantity;
    /**
     * 单据状态：1-已保存 2-已审核 3-已出库
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}
