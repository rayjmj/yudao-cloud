package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 简历跟进记录 DO
 */
@TableName("hr_resume_follow_up")
@KeySequence("hr_resume_follow_up_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrResumeFollowUpDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 简历ID */
    private Long resumeId;
    /** 类型: 0备注 1状态变更 2面试记录 3标签变更 */
    private Integer type;
    /** 内容 */
    private String content;
    /** 旧状态 */
    private Integer oldStatus;
    /** 新状态 */
    private Integer newStatus;

}
