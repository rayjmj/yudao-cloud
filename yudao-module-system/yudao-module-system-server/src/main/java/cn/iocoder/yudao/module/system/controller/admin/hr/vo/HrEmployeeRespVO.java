package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 员工档案 Response VO")
@Data
public class HrEmployeeRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "关联系统用户ID")
    private Long userId;

    @Schema(description = "工号")
    private String employeeNo;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "性别")
    private Integer gender;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "出生日期")
    private LocalDate birthDate;

    @Schema(description = "学历")
    private Integer education;

    @Schema(description = "入职日期")
    private LocalDate entryDate;

    @Schema(description = "转正日期")
    private LocalDate regularizationDate;

    @Schema(description = "劳动合同起始日")
    private LocalDate contractStartDate;

    @Schema(description = "劳动合同到期日")
    private LocalDate contractEndDate;

    @Schema(description = "职级")
    private Integer jobLevel;

    @Schema(description = "类型")
    private Integer employeeType;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "离职日期")
    private LocalDate leaveDate;

    @Schema(description = "紧急联系人")
    private String emergencyContact;

    @Schema(description = "紧急联系人电话")
    private String emergencyMobile;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
