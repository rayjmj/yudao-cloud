package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@TableName("hr_employee_salary")
@KeySequence("hr_employee_salary_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrEmployeeSalaryDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long employeeId;
    private Long structureId;
    private Long insuranceSchemeId;
    private BigDecimal baseSalary;
    private BigDecimal postSalary;
    private BigDecimal performanceSalary;
    private BigDecimal insuranceBase;
    private BigDecimal housingFundBase;
    private String bankName;
    private String bankAccount;
    private LocalDate effectiveDate;
    private String processInstanceId;
    /**
     * 审批状态
     */
    private Integer status;
}
