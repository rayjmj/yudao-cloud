package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("hr_salary_item")
@KeySequence("hr_salary_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrSalaryItemDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long structureId;
    private String name;
    private String code;
    private Integer itemType;
    private Integer category;
    private String calcFormula;
    private Long accountId;
    private Integer sort;
}
