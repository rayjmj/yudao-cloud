package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.uditrace;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM UDI追溯 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ComplianceUdiTraceRespVO {

    @Schema(description = "主键编号", example = "1")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "产品编号", example = "100")
    private Long productId;

    @Schema(description = "产品名称", example = "一次性使用无菌注射器")
    @ExcelProperty("产品名称")
    private String productName;

    @Schema(description = "UDI码", example = "(01)06901234567890(17)251231(10)L001(21)SN001")
    @ExcelProperty("UDI码")
    private String udiCode;

    @Schema(description = "批次号", example = "L001")
    @ExcelProperty("批次号")
    private String batchNo;

    @Schema(description = "序列号", example = "SN001")
    @ExcelProperty("序列号")
    private String serialNo;

    @Schema(description = "生产日期", example = "2025-01-01")
    @ExcelProperty("生产日期")
    private LocalDate manufactureDate;

    @Schema(description = "有效期至", example = "2025-12-31")
    @ExcelProperty("有效期至")
    private LocalDate expiryDate;

    @Schema(description = "供应商编号", example = "200")
    private Long supplierId;

    @Schema(description = "经销商编号", example = "300")
    private Long dealerId;

    @Schema(description = "医院客户编号", example = "400")
    private Long customerId;

    @Schema(description = "医院客户名称", example = "某某医院")
    @ExcelProperty("医院名称")
    private String customerName;

    @Schema(description = "销售订单编号", example = "500")
    private Long saleOrderId;

    @Schema(description = "出库单编号", example = "600")
    private Long stockOutId;

    @Schema(description = "追溯状态（1-在库 2-已出库 3-已到院 4-已召回）", example = "1")
    @ExcelProperty("追溯状态")
    private Integer traceStatus;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
