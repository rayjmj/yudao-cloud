package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "管理后台 - ERP 开票申请新增/修改 Request VO")
@Data
public class ErpInvoiceApplySaveReqVO {

    @Schema(description = "申请ID", example = "1")
    private Long id;

    @Schema(description = "申请类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "申请类型不能为空")
    private Integer applyType;

    @Schema(description = "关联订单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "关联订单不能为空")
    private Long orderId;

    @Schema(description = "客户/供应商ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "客户/供应商不能为空")
    private Long partnerId;

    @Schema(description = "申请金额", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "申请金额不能为空")
    private BigDecimal applyAmount;

    @Schema(description = "发票抬头", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "发票抬头不能为空")
    private String invoiceTitle;

    @Schema(description = "税号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "税号不能为空")
    private String taxNo;

    @Schema(description = "备注")
    private String remark;
}
