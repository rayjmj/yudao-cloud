package cn.iocoder.yudao.module.erp.dal.dataobject.stock;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

@TableName(value = "erp_stock_transfer_suggestion")
@KeySequence("erp_stock_transfer_suggestion_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpStockTransferSuggestionDO extends BaseDO {

    @TableId
    private Long id;

    private Long productId;
    private Long fromWarehouseId;
    private Long toWarehouseId;
    private BigDecimal suggestedQuantity;
    private BigDecimal fromStock;
    private BigDecimal toStock;
    private String reason;
    /**
     * 状态：0-待处理 1-已采纳 2-已忽略
     */
    private Integer status;

}
