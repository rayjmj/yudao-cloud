package cn.iocoder.yudao.module.erp.controller.admin.production.vo.workorder;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - ERP 生产工单 新增/修改 Request VO")
@Data
public class ErpWorkOrderSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "BOM编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "BOM编号不能为空")
    private Long bomId;

    @Schema(description = "计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "计划数量不能为空")
    private BigDecimal planQuantity;

    @Schema(description = "仓库编号")
    private Long warehouseId;

    @Schema(description = "计划开始日期")
    private LocalDate planStartDate;

    @Schema(description = "计划结束日期")
    private LocalDate planEndDate;

    @Schema(description = "备注")
    private String remark;

}
