package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 发票 Response VO")
@Data
public class ErpInvoiceRespVO {

    @Schema(description = "发票ID", example = "1")
    private Long id;

    @Schema(description = "发票号", example = "INV20240101")
    private String invoiceNo;

    @Schema(description = "发票类型", example = "1")
    private Integer invoiceType;

    @Schema(description = "发票代码", example = "031001900111")
    private String invoiceCode;

    @Schema(description = "发票号码", example = "12345678")
    private String invoiceNumber;

    @Schema(description = "开票日期")
    private LocalDateTime invoiceDate;

    @Schema(description = "购方名称")
    private String buyerName;

    @Schema(description = "购方税号")
    private String buyerTaxNo;

    @Schema(description = "销方名称")
    private String sellerName;

    @Schema(description = "销方税号")
    private String sellerTaxNo;

    @Schema(description = "价税合计")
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

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "认证日期")
    private LocalDateTime verifyDate;

    @Schema(description = "发票文件URL")
    private String fileUrl;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
