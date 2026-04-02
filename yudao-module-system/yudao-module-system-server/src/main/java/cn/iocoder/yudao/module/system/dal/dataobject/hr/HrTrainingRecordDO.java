package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("hr_training_record")
@KeySequence("hr_training_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrTrainingRecordDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long courseId;
    private Long employeeId;
    private Integer attendStatus;
    private Integer score;
    private String feedback;
}
