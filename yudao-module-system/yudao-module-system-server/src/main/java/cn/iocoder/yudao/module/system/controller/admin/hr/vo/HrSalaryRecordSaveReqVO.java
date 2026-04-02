package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Schema(description = "月度薪资保存 Request VO")
@Data
public class HrSalaryRecordSaveReqVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "薪资月份", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-03")
    @NotBlank(message = "薪资月份不能为空")
    private String salaryMonth;
    @Schema(description = "部门ID")
    private Long deptId;
    @Schema(description = "应发人数")
    private Integer totalEmployees;
    @Schema(description = "应发合计")
    private BigDecimal totalGross;
    @Schema(description = "扣款合计")
    private BigDecimal totalDeduction;
    @Schema(description = "实发合计")
    private BigDecimal totalNet;
    @Schema(description = "单位承担合计")
    private BigDecimal totalCompanyCost;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "BPM审批ID")
    private String processInstanceId;
    @Schema(description = "ERP付款单ID")
    private Long paymentId;
    @Schema(description = "会计凭证ID")
    private Long journalEntryId;
}
