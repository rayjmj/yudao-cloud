package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.math.BigDecimal;

@TableName("hr_tax_cumulative")
@KeySequence("hr_tax_cumulative_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrTaxCumulativeDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long employeeId;
    private Integer taxYear;
    private BigDecimal cumulativeIncome;
    private BigDecimal cumulativeDeduction;
    private BigDecimal cumulativeSpecial;
    private BigDecimal cumulativeAdditional;
    private BigDecimal cumulativeTax;
}
