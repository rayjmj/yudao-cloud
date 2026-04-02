package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "管理后台 - 员工档案新增/修改 Request VO")
@Data
public class HrEmployeeSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "关联系统用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "关联用户不能为空")
    private Long userId;

    @Schema(description = "工号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "工号不能为空")
    private String employeeNo;

    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "姓名不能为空")
    private String name;

    @Schema(description = "性别：1-男 2-女")
    private Integer gender;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "出生日期")
    private LocalDate birthDate;

    @Schema(description = "学历：1-高中 2-大专 3-本科 4-硕士 5-博士")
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

    @Schema(description = "类型：1-正式 2-试用 3-实习 4-外包")
    private Integer employeeType;

    @Schema(description = "状态：0-在职 1-离职")
    private Integer status;

    @Schema(description = "离职日期")
    private LocalDate leaveDate;

    @Schema(description = "紧急联系人")
    private String emergencyContact;

    @Schema(description = "紧急联系人电话")
    private String emergencyMobile;

}
