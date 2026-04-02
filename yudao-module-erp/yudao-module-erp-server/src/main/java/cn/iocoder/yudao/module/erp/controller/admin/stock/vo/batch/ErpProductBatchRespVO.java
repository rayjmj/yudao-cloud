package cn.iocoder.yudao.module.erp.controller.admin.stock.vo.batch;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 产品批次 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ErpProductBatchRespVO {

    @Schema(description = "批次编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("批次编号")
    private Long id;

    @Schema(description = "批次号", requiredMode = Schema.RequiredMode.REQUIRED, example = "PC20260401000001")
    @ExcelProperty("批次号")
    private String batchNo;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @ExcelProperty("产品编号")
    private Long productId;

    @Schema(description = "产品名称", example = "角膜塑形镜")
    @ExcelProperty("产品名称")
    private String productName;

    @Schema(description = "生产日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("生产日期")
    private LocalDate manufactureDate;

    @Schema(description = "有效期至", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("有效期至")
    private LocalDate expiryDate;

    @Schema(description = "入库总数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "1000")
    @ExcelProperty("入库总数量")
    private BigDecimal totalCount;

    @Schema(description = "剩余可用数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "800")
    @ExcelProperty("剩余可用数量")
    private BigDecimal remainCount;

    @Schema(description = "批次状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @ExcelProperty("批次状态")
    private Integer status;

    @Schema(description = "供应商编号", example = "1")
    private Long supplierId;

    @Schema(description = "供应商名称", example = "温州工厂")
    @ExcelProperty("供应商名称")
    private String supplierName;

    @Schema(description = "备注", example = "温州工厂第三批次")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
