package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 入职审批 DO
 */
@TableName("hr_onboarding")
@KeySequence("hr_onboarding_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrOnboardingDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 关联简历ID */
    private Long resumeId;
    /** 候选人姓名 */
    private String name;
    /** 入职部门 */
    private Long deptId;
    /** 入职岗位 */
    private Long postId;
    /** 入职日期 */
    private LocalDate entryDate;
    /** 薪资（元/月） */
    private Integer salary;
    /** 备注 */
    private String remark;
    /** 状态: 0待审批 1审批中 2已通过 3已驳回 */
    private Integer status;
    /** BPM流程实例ID */
    private String processInstanceId;
    /** 审批通过后生成的员工ID */
    private Long employeeId;

}
