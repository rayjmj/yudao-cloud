package cn.iocoder.yudao.module.erp.controller.admin.production.vo.picking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - ERP 领料单 新增/修改 Request VO")
@Data
public class ErpMaterialPickingSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "生产工单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "生产工单编号不能为空")
    private Long workOrderId;

    @Schema(description = "仓库编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "仓库编号不能为空")
    private Long warehouseId;

    @Schema(description = "领料日期")
    private LocalDate pickDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "领料明细")
    @NotNull(message = "领料明细不能为空")
    private List<Item> items;

    @Data
    public static class Item {
        @Schema(description = "明细编号")
        private Long id;

        @Schema(description = "物料编号", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "物料编号不能为空")
        private Long materialId;

        @Schema(description = "需求数量")
        private BigDecimal requiredQty;

        @Schema(description = "实际领料数量", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "领料数量不能为空")
        private BigDecimal pickedQty;

        @Schema(description = "批次编号")
        private Long batchId;

        @Schema(description = "库位编号")
        private Long locationId;
    }

}
