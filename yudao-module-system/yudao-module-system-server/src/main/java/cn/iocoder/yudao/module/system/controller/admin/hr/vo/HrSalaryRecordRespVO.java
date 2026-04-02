package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "月度薪资 Response VO")
@Data
public class HrSalaryRecordRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "薪资月份", example = "2026-03")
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
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
