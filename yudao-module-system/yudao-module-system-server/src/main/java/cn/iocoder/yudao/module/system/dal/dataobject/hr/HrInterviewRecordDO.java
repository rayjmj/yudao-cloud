package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 面试记录 DO
 */
@TableName("hr_interview_record")
@KeySequence("hr_interview_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrInterviewRecordDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 简历ID */
    private Long resumeId;
    /** 面试轮次 */
    private Integer round;
    /** 轮次名称 */
    private String roundName;
    /** 面试官用户ID */
    private Long interviewerUserId;
    /** 面试时间 */
    private LocalDateTime interviewTime;
    /** 时长（分钟） */
    private Integer duration;
    /** 结果: 0待反馈 1通过 2未通过 3待定 */
    private Integer result;
    /** 面试评价 */
    private String evaluation;
    /** 综合评分（1-5） */
    private Integer score;

}
