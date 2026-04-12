package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 简历工作经历 DO
 */
@TableName("hr_resume_work_exp")
@KeySequence("hr_resume_work_exp_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrResumeWorkExpDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 简历ID */
    private Long resumeId;
    /** 公司名称 */
    private String company;
    /** 职位 */
    private String position;
    /** 部门 */
    private String department;
    /** 入职时间 */
    private LocalDate startDate;
    /** 离职时间 */
    private LocalDate endDate;
    /** 是否在职 0否 1是 */
    private Integer isCurrent;
    /** 工作描述 */
    private String description;

}
