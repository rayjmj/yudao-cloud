package cn.iocoder.yudao.module.erp.controller.admin.production.vo.picking;

import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 领料单 Response VO")
@Data
public class ErpMaterialPickingRespVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "领料单号")
    @ExcelProperty("领料单号")
    private String pickingNo;

    @Schema(description = "工单编号")
    private Long workOrderId;

    @Schema(description = "工单号")
    @ExcelProperty("工单号")
    private String workOrderNo;

    @Schema(description = "仓库编号")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    @ExcelProperty("仓库名称")
    private String warehouseName;

    @Schema(description = "状态")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "领料日期")
    @ExcelProperty("领料日期")
    private LocalDate pickDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "领料明细")
    private List<Item> items;

    @Data
    public static class Item {
        @Schema(description = "明细编号")
        private Long id;
        @Schema(description = "物料编号")
        private Long materialId;
        @Schema(description = "物料名称")
        private String materialName;
        @Schema(description = "需求数量")
        private BigDecimal requiredQty;
        @Schema(description = "实际领料数量")
        private BigDecimal pickedQty;
        @Schema(description = "批次编号")
        private Long batchId;
        @Schema(description = "批次号")
        private String batchNo;
        @Schema(description = "库位编号")
        private Long locationId;
    }

}
