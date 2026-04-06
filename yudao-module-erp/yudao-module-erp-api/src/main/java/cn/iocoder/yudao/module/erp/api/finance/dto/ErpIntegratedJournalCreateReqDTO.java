package cn.iocoder.yudao.module.erp.api.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * OA / HR 等业务系统触发 ERP 记账凭证（借费用或薪酬成本，贷银行存款等）
 */
@Schema(description = "RPC - 集成记账凭证创建")
@Data
public class ErpIntegratedJournalCreateReqDTO {

    @Schema(description = "来源类型：OA_EXPENSE、HR_PAYROLL", example = "OA_EXPENSE", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "来源类型不能为空")
    private String sourceType;

    @Schema(description = "来源业务主键", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "来源业务主键不能为空")
    private Long sourceId;

    @Schema(description = "记账日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "记账日期不能为空")
    private LocalDate postingDate;

    @Schema(description = "借方科目编号（费用/薪酬等）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "借方科目不能为空")
    private Long debitAccountId;

    @Schema(description = "贷方科目编码，默认 1002 银行存款", example = "1002")
    private String creditAccountCode;

    @Schema(description = "金额", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "金额不能为空")
    private BigDecimal amount;

    @Schema(description = "成本中心编号")
    private Long costCenterId;

    @Schema(description = "备注")
    private String remark;

}
