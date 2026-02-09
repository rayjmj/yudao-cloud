package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * CRM 订单产品明细 DO
 *
 * @author qoder
 */
@TableName("crm_order_product")
@KeySequence("crm_order_product_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmOrderProductDO extends BaseDO {

    /**
     * 明细ID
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
     * 产品单位
     */
    private String productUnit;
    /**
     * 产品单价
     */
    private BigDecimal productPrice;
    /**
     * 订单价格
     */
    private BigDecimal orderPrice;
    /**
     * 数量
     */
    private Integer count;
    /**
     * 总价
     */
    private BigDecimal totalPrice;
    /**
     * 规格型号
     */
    private String specModel;
    /**
     * 基弧(BC)
     */
    private String bc;
    /**
     * 度数(Power)
     */
    private String power;
    /**
     * 直径(DIA)
     */
    private String dia;
    /**
     * 轴向(AXIS)
     */
    private String axis;
    /**
     * 散光度(CYL)
     */
    private String cyl;
    /**
     * 左右眼：L-左眼 R-右眼
     */
    private String eyeSide;
    /**
     * 使用类型
     */
    private String useType;
    /**
     * 生产厂家
     */
    private String manufacturer;
    /**
     * 批号
     */
    private String batchNo;
    /**
     * 生产日期
     */
    private LocalDate productionDate;
    /**
     * 有效期限
     */
    private LocalDate expiryDate;
    /**
     * 订单状态
     */
    private String orderStatus;
    /**
     * 库存数量
     */
    private Integer stockQuantity;
    /**
     * 已发数量
     */
    private Integer deliveredQuantity;
    /**
     * 备注
     */
    private String remark;

}
