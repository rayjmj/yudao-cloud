package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("hr_salary_structure")
@KeySequence("hr_salary_structure_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrSalaryStructureDO extends TenantBaseDO {
    @TableId
    private Long id;
    private String name;
    private String applyPostIds;
    private Integer status;
    private String remark;
}
