package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 开票申请 Response VO")
@Data
public class ErpInvoiceApplyRespVO {

    @Schema(description = "申请ID", example = "1")
    private Long id;

    @Schema(description = "申请单号", example = "APPLY20240101")
    private String applyNo;

    @Schema(description = "申请类型", example = "1")
    private Integer applyType;

    @Schema(description = "关联订单ID")
    private Long orderId;

    @Schema(description = "客户/供应商ID")
    private Long partnerId;

    @Schema(description = "申请金额")
    private BigDecimal applyAmount;

    @Schema(description = "发票抬头")
    private String invoiceTitle;

    @Schema(description = "税号")
    private String taxNo;

    @Schema(description = "申请日期")
    private LocalDateTime applyDate;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "审核人")
    private Long auditorId;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "发票ID")
    private Long invoiceId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
