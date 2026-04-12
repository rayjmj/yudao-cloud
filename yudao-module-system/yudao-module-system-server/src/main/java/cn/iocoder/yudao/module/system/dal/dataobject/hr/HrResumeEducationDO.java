package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 简历教育经历 DO
 */
@TableName("hr_resume_education")
@KeySequence("hr_resume_education_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrResumeEducationDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 简历ID */
    private Long resumeId;
    /** 学校名称 */
    private String school;
    /** 专业 */
    private String major;
    /** 学历 */
    private Integer degree;
    /** 开始时间 */
    private LocalDate startDate;
    /** 结束时间 */
    private LocalDate endDate;
    /** 在校经历 */
    private String description;

}
