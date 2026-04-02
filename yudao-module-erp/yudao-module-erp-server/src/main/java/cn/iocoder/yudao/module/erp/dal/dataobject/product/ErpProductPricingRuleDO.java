package cn.iocoder.yudao.module.erp.dal.dataobject.product;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName(value = "erp_product_price")
@KeySequence("erp_product_price_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpProductPricingRuleDO extends BaseDO {

    @TableId
    private Long id;

    private Long productId;
    private Long customerId;
    private Integer customerLevel;
    private BigDecimal minQuantity;
    private BigDecimal price;
    private Integer priority;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer status;

}
