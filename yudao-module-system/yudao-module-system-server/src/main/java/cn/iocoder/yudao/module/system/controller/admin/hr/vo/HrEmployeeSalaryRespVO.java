package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "员工薪资档案 Response VO")
@Data
public class HrEmployeeSalaryRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "员工ID")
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
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
