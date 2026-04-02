package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.time.LocalDate;

@TableName("hr_training_plan")
@KeySequence("hr_training_plan_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrTrainingPlanDO extends TenantBaseDO {
    @TableId
    private Long id;
    private String name;
    private String targetAudience;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
    private String remark;
}
