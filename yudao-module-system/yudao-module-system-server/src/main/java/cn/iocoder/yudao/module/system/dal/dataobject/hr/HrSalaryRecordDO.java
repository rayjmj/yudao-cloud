package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.math.BigDecimal;

@TableName("hr_salary_record")
@KeySequence("hr_salary_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrSalaryRecordDO extends TenantBaseDO {
    @TableId
    private Long id;
    private String salaryMonth;
    private Long deptId;
    private Integer totalEmployees;
    private BigDecimal totalGross;
    private BigDecimal totalDeduction;
    private BigDecimal totalNet;
    private BigDecimal totalCompanyCost;
    private Integer status;
    private String processInstanceId;
    private Long paymentId;
    private Long journalEntryId;
}
