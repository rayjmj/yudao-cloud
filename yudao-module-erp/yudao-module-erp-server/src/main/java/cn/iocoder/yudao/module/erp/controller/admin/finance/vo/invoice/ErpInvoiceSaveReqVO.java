package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 发票新增/修改 Request VO")
@Data
public class ErpInvoiceSaveReqVO {

    @Schema(description = "发票ID", example = "1")
    private Long id;

    @Schema(description = "发票类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "发票类型不能为空")
    private Integer invoiceType;

    @Schema(description = "发票代码", example = "031001900111")
    private String invoiceCode;

    @Schema(description = "发票号码", requiredMode = Schema.RequiredMode.REQUIRED, example = "12345678")
    @NotNull(message = "发票号码不能为空")
    private String invoiceNumber;

    @Schema(description = "开票日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "开票日期不能为空")
    private LocalDateTime invoiceDate;

    @Schema(description = "购方名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "购方名称不能为空")
    private String buyerName;

    @Schema(description = "购方税号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "购方税号不能为空")
    private String buyerTaxNo;

    @Schema(description = "销方名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "销方名称不能为空")
    private String sellerName;

    @Schema(description = "销方税号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "销方税号不能为空")
    private String sellerTaxNo;

    @Schema(description = "价税合计", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "价税合计不能为空")
    private BigDecimal totalAmount;

    @Schema(description = "不含税金额")
    private BigDecimal taxExclusiveAmount;

    @Schema(description = "税额")
    private BigDecimal taxAmount;

    @Schema(description = "税率")
    private BigDecimal taxRate;

    @Schema(description = "关联业务单据ID")
    private Long bizId;

    @Schema(description = "业务类型")
    private Integer bizType;

    @Schema(description = "发票文件URL")
    private String fileUrl;

    @Schema(description = "备注")
    private String remark;
}
