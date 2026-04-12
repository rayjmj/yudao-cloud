package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 简历项目经历 DO
 */
@TableName("hr_resume_project_exp")
@KeySequence("hr_resume_project_exp_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrResumeProjectExpDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 简历ID */
    private Long resumeId;
    /** 项目名称 */
    private String projectName;
    /** 担任角色 */
    private String role;
    /** 开始时间 */
    private LocalDate startDate;
    /** 结束时间 */
    private LocalDate endDate;
    /** 项目描述 */
    private String description;

}
