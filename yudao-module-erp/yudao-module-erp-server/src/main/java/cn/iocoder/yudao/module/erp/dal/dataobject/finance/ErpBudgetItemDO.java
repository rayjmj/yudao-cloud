package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * ERP 预算明细 DO
 */
@TableName("erp_budget_item")
@KeySequence("erp_budget_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpBudgetItemDO extends BaseDO {

    @TableId
    private Long id;
    private Long budgetId;
    private Long accountId;
    private Long fiscalPeriodId;
    private BigDecimal budgetAmount;

}
