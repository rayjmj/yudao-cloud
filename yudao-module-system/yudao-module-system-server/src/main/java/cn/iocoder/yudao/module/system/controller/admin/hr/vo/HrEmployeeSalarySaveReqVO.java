package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "员工薪资档案保存 Request VO")
@Data
public class HrEmployeeSalarySaveReqVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "员工ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "员工ID不能为空")
    private Long employeeId;
    @Schema(description = "薪资结构ID")
    private Long structureId;
    @Schema(description = "社保方案ID")
    private Long insuranceSchemeId;
    @Schema(description = "基本工资")
    private BigDecimal baseSalary;
    @Schema(description = "岗位工资")
    private BigDecimal postSalary;
    @Schema(description = "绩效工资基数")
    private BigDecimal performanceSalary;
    @Schema(description = "社保缴费基数")
    private BigDecimal insuranceBase;
    @Schema(description = "公积金缴费基数")
    private BigDecimal housingFundBase;
    @Schema(description = "工资卡银行")
    private String bankName;
    @Schema(description = "工资卡账号")
    private String bankAccount;
    @Schema(description = "生效日期")
    private LocalDate effectiveDate;
    @Schema(description = "调薪审批流ID")
    private String processInstanceId;
}
