package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.time.LocalDate;

@TableName("hr_recruitment_demand")
@KeySequence("hr_recruitment_demand_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrRecruitmentDemandDO extends TenantBaseDO {
    @TableId
    private Long id;
    private String positionName;
    private Long deptId;
    private Integer count;
    private String requirements;
    private LocalDate deadline;
    private Long recruiterId;
    private Integer status;
    private String processInstanceId;
}
