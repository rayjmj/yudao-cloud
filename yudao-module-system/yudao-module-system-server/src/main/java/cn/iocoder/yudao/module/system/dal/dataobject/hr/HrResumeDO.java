package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 简历主表 DO
 */
@TableName("hr_resume")
@KeySequence("hr_resume_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrResumeDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 姓名 */
    private String name;
    /** 性别 */
    private Integer gender;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 头像URL */
    private String avatarUrl;
    /** 出生日期 */
    private LocalDate birthDate;
    /** 现居城市 */
    private String currentCity;
    /** 工作年限 */
    private Integer workYears;
    /** 最高学历 */
    private Integer highestEducation;
    /** 当前公司 */
    private String currentCompany;
    /** 当前职位 */
    private String currentPosition;
    /** 求职状态: 0在职 1离职 2在职看机会 */
    private Integer jobStatus;
    /** 期望职位 */
    private String expectedPosition;
    /** 期望城市 */
    private String expectedCity;
    /** 期望薪资下限（元/月） */
    private Integer expectedSalaryMin;
    /** 期望薪资上限（元/月） */
    private Integer expectedSalaryMax;
    /** 可到岗日期 */
    private LocalDate availableDate;
    /** 自我评价 */
    private String selfEvaluation;
    /** 简历附件URL */
    private String resumeUrl;
    /** 来源渠道 */
    private Integer source;
    /** 来源备注 */
    private String sourceRemark;
    /** 状态: 0待筛选 1筛选通过 2面试中 3已发Offer 4已入职 5已淘汰 6人才库 */
    private Integer status;
    /** 淘汰原因 */
    private String eliminateReason;
    /** 所属人才库分组ID */
    private Long talentPoolId;
    /** 关联招聘需求ID */
    private Long demandId;
    /** 负责人用户ID */
    private Long ownerUserId;
    /** 备注 */
    private String remark;
    /** 入职审批流程实例ID */
    private String processInstanceId;

}
