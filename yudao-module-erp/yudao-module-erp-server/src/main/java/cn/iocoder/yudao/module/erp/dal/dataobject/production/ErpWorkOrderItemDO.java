package cn.iocoder.yudao.module.erp.dal.dataobject.production;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

@TableName("erp_work_order_item")
@KeySequence("erp_work_order_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpWorkOrderItemDO extends BaseDO {

    @TableId
    private Long id;
    private Long workOrderId;
    private Long materialId;
    private BigDecimal requiredQuantity;
    private BigDecimal pickedQuantity;
    private Long unitId;

}
