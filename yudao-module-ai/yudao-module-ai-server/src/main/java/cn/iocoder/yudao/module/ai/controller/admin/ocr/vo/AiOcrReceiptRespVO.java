package cn.iocoder.yudao.module.ai.controller.admin.ocr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - AI OCR 收据/票据识别结果 Response VO")
@Data
public class AiOcrReceiptRespVO {

    @Schema(description = "消费日期（YYYY-MM-DD）", example = "2025-04-10")
    private String expenseDate;

    @Schema(description = "费用类别", example = "餐饮")
    private String category;

    @Schema(description = "金额", example = "158.00")
    private BigDecimal amount;

    @Schema(description = "发票号（如有）", example = "01234567")
    private String invoiceNo;

    @Schema(description = "发票类型", example = "1")
    private Integer invoiceType;

    @Schema(description = "税额（如有）", example = "15.80")
    private BigDecimal taxAmount;

    @Schema(description = "备注/摘要", example = "商务午餐")
    private String remark;

    @Schema(description = "原始图片 URL", example = "https://oss.xxx.com/receipt_001.jpg")
    private String fileUrl;

    @Schema(description = "识别置信度 0-100", example = "90")
    private Integer confidence;

}
