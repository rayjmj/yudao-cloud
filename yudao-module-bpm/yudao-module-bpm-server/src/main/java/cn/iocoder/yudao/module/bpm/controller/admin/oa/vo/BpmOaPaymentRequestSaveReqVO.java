package cn.iocoder.yudao.module.bpm.controller.admin.oa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "付款申请保存 Request VO")
@Data
public class BpmOaPaymentRequestSaveReqVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "申请人ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "申请人ID不能为空")
    private Long userId;
    @Schema(description = "申请单号")
    private String requestNo;
    @Schema(description = "付款类型")
    private Integer paymentType;
    @Schema(description = "收款方名称")
    private String payeeName;
    @Schema(description = "收款银行")
    private String payeeBank;
    @Schema(description = "收款账号")
    private String payeeAccount;
    @Schema(description = "金额")
    private BigDecimal amount;
    @Schema(description = "费用归属部门")
    private Long deptId;
    @Schema(description = "关联合同编号")
    private String contractNo;
    @Schema(description = "是否已收到发票")
    private Boolean invoiceReceived;
    @Schema(description = "期望付款日期")
    private LocalDate expectedDate;
    @Schema(description = "付款事由")
    private String description;
    @Schema(description = "状态", example = "0")
    private Integer status;
}
