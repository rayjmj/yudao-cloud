package cn.iocoder.yudao.module.erp.controller.admin.stock.vo.batch;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - ERP 产品批次新增/修改 Request VO")
@Data
public class ErpProductBatchSaveReqVO {

    @Schema(description = "批次编号", example = "1")
    private Long id;

    @Schema(description = "批次号", requiredMode = Schema.RequiredMode.REQUIRED, example = "PC20260401000001")
    @NotEmpty(message = "批次号不能为空")
    private String batchNo;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "生产日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "生产日期不能为空")
    private LocalDate manufactureDate;

    @Schema(description = "有效期至", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "有效期至不能为空")
    private LocalDate expiryDate;

    @Schema(description = "入库总数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "1000")
    @NotNull(message = "入库总数量不能为空")
    private BigDecimal totalCount;

    @Schema(description = "剩余可用数量", example = "800")
    private BigDecimal remainCount;

    @Schema(description = "批次状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "批次状态不能为空")
    private Integer status;

    @Schema(description = "供应商编号", example = "1")
    private Long supplierId;

    @Schema(description = "备注", example = "温州工厂第三批次")
    private String remark;

}
