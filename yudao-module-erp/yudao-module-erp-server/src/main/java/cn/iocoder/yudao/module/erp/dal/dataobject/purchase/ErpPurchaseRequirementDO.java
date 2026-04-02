package cn.iocoder.yudao.module.erp.dal.dataobject.purchase;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@TableName("erp_purchase_requirement")
@KeySequence("erp_purchase_requirement_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpPurchaseRequirementDO extends BaseDO {

    @TableId
    private Long id;
    private String no;
    private Long productId;
    private Long warehouseId;
    private BigDecimal requiredQuantity;
    private BigDecimal currentStock;
    private BigDecimal safetyStock;
    private BigDecimal suggestedQuantity;
    private LocalDate requiredDate;
    private Integer sourceType;
    private Long sourceId;
    private Integer status;
    private Long purchaseOrderId;
    private String remark;

}
