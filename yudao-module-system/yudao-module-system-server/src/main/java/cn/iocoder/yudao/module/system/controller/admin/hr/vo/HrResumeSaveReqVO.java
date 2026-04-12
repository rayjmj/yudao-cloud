package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - 简历新增/修改 Request VO")
@Data
public class HrResumeSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "姓名不能为空")
    private String name;

    @Schema(description = "性别")
    private Integer gender;

    @Schema(description = "手机号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "手机号不能为空")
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

    @Schema(description = "求职状态: 0在职 1离职 2在职看机会")
    private Integer jobStatus;

    @Schema(description = "期望职位")
    private String expectedPosition;

    @Schema(description = "期望城市")
    private String expectedCity;

    @Schema(description = "期望薪资下限（元/月）")
    private Integer expectedSalaryMin;

    @Schema(description = "期望薪资上限（元/月）")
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

    @Schema(description = "关联招聘需求ID")
    private Long demandId;

    @Schema(description = "负责人用户ID")
    private Long ownerUserId;

    @Schema(description = "备注")
    private String remark;

    // ===== 子表：教育经历 =====
    @Schema(description = "教育经历列表")
    private List<Education> educations;

    // ===== 子表：工作经历 =====
    @Schema(description = "工作经历列表")
    private List<WorkExp> workExps;

    // ===== 子表：项目经历 =====
    @Schema(description = "项目经历列表")
    private List<ProjectExp> projectExps;

    // ===== 标签 =====
    @Schema(description = "标签ID列表")
    private List<Long> tagIds;

    @Schema(description = "教育经历")
    @Data
    public static class Education {
        @Schema(description = "学校名称")
        private String school;
        @Schema(description = "专业")
        private String major;
        @Schema(description = "学历")
        private Integer degree;
        @Schema(description = "开始时间")
        private LocalDate startDate;
        @Schema(description = "结束时间")
        private LocalDate endDate;
        @Schema(description = "在校经历")
        private String description;
    }

    @Schema(description = "工作经历")
    @Data
    public static class WorkExp {
        @Schema(description = "公司名称")
        private String company;
        @Schema(description = "职位")
        private String position;
        @Schema(description = "部门")
        private String department;
        @Schema(description = "入职时间")
        private LocalDate startDate;
        @Schema(description = "离职时间")
        private LocalDate endDate;
        @Schema(description = "是否在职")
        private Integer isCurrent;
        @Schema(description = "工作描述")
        private String description;
    }

    @Schema(description = "项目经历")
    @Data
    public static class ProjectExp {
        @Schema(description = "项目名称")
        private String projectName;
        @Schema(description = "担任角色")
        private String role;
        @Schema(description = "开始时间")
        private LocalDate startDate;
        @Schema(description = "结束时间")
        private LocalDate endDate;
        @Schema(description = "项目描述")
        private String description;
    }

}
