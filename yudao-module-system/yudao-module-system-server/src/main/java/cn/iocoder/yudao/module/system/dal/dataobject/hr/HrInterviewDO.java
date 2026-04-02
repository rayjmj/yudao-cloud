package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.time.LocalDateTime;

@TableName("hr_interview")
@KeySequence("hr_interview_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrInterviewDO extends TenantBaseDO {
    @TableId
    private Long id;
    private Long candidateId;
    private Integer round;
    private LocalDateTime interviewTime;
    private String interviewerIds;
    private String result;
    private String comment;
}
