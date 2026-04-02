package cn.iocoder.yudao.module.erp.dal.dataobject.production;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

@TableName("erp_material_picking_item")
@KeySequence("erp_material_picking_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpMaterialPickingItemDO extends BaseDO {

    @TableId
    private Long id;
    private Long pickingId;
    private Long materialId;
    private BigDecimal requiredQty;
    private BigDecimal pickedQty;
    private Long batchId;
    private Long locationId;

}
