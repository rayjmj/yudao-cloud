package cn.iocoder.yudao.module.ai.controller.admin.ocr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - AI OCR 发票识别结果 Response VO")
@Data
public class AiOcrInvoiceRespVO {

    @Schema(description = "发票类型：1=销项, 2=进项, 3=费用", example = "2")
    private Integer invoiceType;

    @Schema(description = "发票代码", example = "3100211130")
    private String invoiceCode;

    @Schema(description = "发票号码", example = "01234567")
    private String invoiceNumber;

    @Schema(description = "开票日期", example = "2025-04-10")
    private String invoiceDate;

    @Schema(description = "购方名称", example = "XX科技有限公司")
    private String buyerName;

    @Schema(description = "购方税号", example = "91310000xxx")
    private String buyerTaxNo;

    @Schema(description = "销方名称", example = "YY有限公司")
    private String sellerName;

    @Schema(description = "销方税号", example = "91310000yyy")
    private String sellerTaxNo;

    @Schema(description = "价税合计", example = "11300.00")
    private BigDecimal totalAmount;

    @Schema(description = "不含税金额", example = "10000.00")
    private BigDecimal taxExclusiveAmount;

    @Schema(description = "税额", example = "1300.00")
    private BigDecimal taxAmount;

    @Schema(description = "税率（%）", example = "13")
    private BigDecimal taxRate;

    @Schema(description = "原始图片/文件 URL", example = "https://oss.xxx.com/invoice_001.jpg")
    private String fileUrl;

    @Schema(description = "识别置信度 0-100", example = "95")
    private Integer confidence;

    @Schema(description = "发票明细行")
    private List<LineItem> rawItems;

    @Data
    @Schema(description = "发票明细行")
    public static class LineItem {

        @Schema(description = "货物/服务名称", example = "办公用品")
        private String name;

        @Schema(description = "数量", example = "10")
        private BigDecimal quantity;

        @Schema(description = "单价", example = "100.00")
        private BigDecimal unitPrice;

        @Schema(description = "金额", example = "1000.00")
        private BigDecimal amount;

        @Schema(description = "税率（%）", example = "13")
        private BigDecimal taxRate;

        @Schema(description = "税额", example = "130.00")
        private BigDecimal taxAmount;
    }

}
