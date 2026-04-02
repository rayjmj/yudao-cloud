package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.math.BigDecimal;

@TableName("hr_salary_record_item")
@KeySequence("hr_salary_record_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrSalaryRecordItemDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long recordId;
    private Long employeeId;
    private BigDecimal baseSalary;
    private BigDecimal postSalary;
    private BigDecimal performanceSalary;
    private BigDecimal performanceRatio;
    private BigDecimal commission;
    private BigDecimal overtimePay;
    private BigDecimal allowance;
    private BigDecimal grossSalary;
    private BigDecimal pensionPersonal;
    private BigDecimal medicalPersonal;
    private BigDecimal unemploymentPersonal;
    private BigDecimal housingFundPersonal;
    private BigDecimal tax;
    private BigDecimal otherDeduction;
    private BigDecimal netSalary;
    private BigDecimal pensionCompany;
    private BigDecimal medicalCompany;
    private BigDecimal unemploymentCompany;
    private BigDecimal injuryCompany;
    private BigDecimal maternityCompany;
    private BigDecimal housingFundCompany;
    private BigDecimal companyTotalCost;
}
