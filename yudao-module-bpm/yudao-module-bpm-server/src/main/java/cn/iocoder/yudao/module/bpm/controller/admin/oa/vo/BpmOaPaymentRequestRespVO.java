package cn.iocoder.yudao.module.bpm.controller.admin.oa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "付款申请 Response VO")
@Data
public class BpmOaPaymentRequestRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "申请人ID")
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
    @Schema(description = "BPM审批ID")
    private String processInstanceId;
    @Schema(description = "付款单ID")
    private Long paymentId;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
