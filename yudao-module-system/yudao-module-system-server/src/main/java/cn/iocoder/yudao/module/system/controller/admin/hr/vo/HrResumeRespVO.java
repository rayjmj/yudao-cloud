package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 简历 Response VO")
@Data
public class HrResumeRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "性别")
    private Integer gender;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "头像URL")
    private String avatarUrl;

    @Schema(description = "出生日期")
    private LocalDate birthDate;

    @Schema(description = "现居城市")
    private String currentCity;

    @Schema(description = "工作年限")
    private Integer workYears;

    @Schema(description = "最高学历")
    private Integer highestEducation;

    @Schema(description = "当前公司")
    private String currentCompany;

    @Schema(description = "当前职位")
    private String currentPosition;

    @Schema(description = "求职状态")
    private Integer jobStatus;

    @Schema(description = "期望职位")
    private String expectedPosition;

    @Schema(description = "期望城市")
    private String expectedCity;

    @Schema(description = "期望薪资下限")
    private Integer expectedSalaryMin;

    @Schema(description = "期望薪资上限")
    private Integer expectedSalaryMax;

    @Schema(description = "可到岗日期")
    private LocalDate availableDate;

    @Schema(description = "自我评价")
    private String selfEvaluation;

    @Schema(description = "简历附件URL")
    private String resumeUrl;

    @Schema(description = "来源渠道")
    private Integer source;

    @Schema(description = "来源备注")
    private String sourceRemark;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "淘汰原因")
    private String eliminateReason;

    @Schema(description = "所属人才库分组ID")
    private Long talentPoolId;

    @Schema(description = "关联招聘需求ID")
    private Long demandId;

    @Schema(description = "负责人用户ID")
    private Long ownerUserId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    // ===== 子表数据 =====
    @Schema(description = "教育经历列表")
    private List<Education> educations;

    @Schema(description = "工作经历列表")
    private List<WorkExp> workExps;

    @Schema(description = "项目经历列表")
    private List<ProjectExp> projectExps;

    @Schema(description = "标签列表")
    private List<Tag> tags;

    @Schema(description = "教育经历")
    @Data
    public static class Education {
        private Long id;
        private String school;
        private String major;
        private Integer degree;
        private LocalDate startDate;
        private LocalDate endDate;
        private String description;
    }

    @Schema(description = "工作经历")
    @Data
    public static class WorkExp {
        private Long id;
        private String company;
        private String position;
        private String department;
        private LocalDate startDate;
        private LocalDate endDate;
        private Integer isCurrent;
        private String description;
    }

    @Schema(description = "项目经历")
    @Data
    public static class ProjectExp {
        private Long id;
        private String projectName;
        private String role;
        private LocalDate startDate;
        private LocalDate endDate;
        private String description;
    }

    @Schema(description = "标签")
    @Data
    public static class Tag {
        private Long id;
        private String name;
        private String color;
    }

}
