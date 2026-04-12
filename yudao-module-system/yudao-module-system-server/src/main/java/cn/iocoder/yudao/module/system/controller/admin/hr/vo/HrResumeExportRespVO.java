package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 简历导出 Response VO")
@Data
@ExcelIgnoreUnannotated
public class HrResumeExportRespVO {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("性别")
    private String genderName;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("出生日期")
    private LocalDate birthDate;

    @ExcelProperty("现居城市")
    private String currentCity;

    @ExcelProperty("工作年限")
    private Integer workYears;

    @ExcelProperty("最高学历")
    private String highestEducationName;

    @ExcelProperty("当前公司")
    private String currentCompany;

    @ExcelProperty("当前职位")
    private String currentPosition;

    @ExcelProperty("求职状态")
    private String jobStatusName;

    @ExcelProperty("期望职位")
    private String expectedPosition;

    @ExcelProperty("期望城市")
    private String expectedCity;

    @ExcelProperty("期望薪资下限")
    private Integer expectedSalaryMin;

    @ExcelProperty("期望薪资上限")
    private Integer expectedSalaryMax;

    @ExcelProperty("来源渠道")
    private String sourceName;

    @ExcelProperty("简历状态")
    private String statusName;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
