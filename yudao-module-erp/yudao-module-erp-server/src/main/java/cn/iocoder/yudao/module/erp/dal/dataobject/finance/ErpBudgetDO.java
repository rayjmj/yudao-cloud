package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * ERP 预算 DO
 */
@TableName("erp_budget")
@KeySequence("erp_budget_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpBudgetDO extends BaseDO {

    @TableId
    private Long id;
    private String name;
    private Long fiscalYearId;
    private Long costCenterId;
    private Integer status;
    private BigDecimal totalAmount;
    private String remark;

}
