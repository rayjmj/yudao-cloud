package cn.iocoder.yudao.module.erp.dal.dataobject.sale;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * ERP 产品标准价目 DO
 *
 * @author yudao
 */
@TableName("erp_product_price")
@KeySequence("erp_product_price_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpProductPriceDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 产品编号
     */
    private Long productId;

    /**
     * 价格类型
     * 1-出厂价 2-总代价 3-省代价 4-市代价 5-医院直销价
     */
    private Integer priceType;

    /**
     * 价格，单位：元
     */
    private BigDecimal price;

    /**
     * 底价（低于此价需审批），单位：元
     */
    private BigDecimal floorPrice;

    /**
     * 状态
     * 0-启用 1-停用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

}
