package cn.iocoder.yudao.module.erp.controller.admin.production.vo.workorder;

import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 生产工单 Response VO")
@Data
public class ErpWorkOrderRespVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "工单编号")
    @ExcelProperty("工单编号")
    private String workOrderNo;

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "产品名称")
    @ExcelProperty("产品名称")
    private String productName;

    @Schema(description = "BOM编号")
    private Long bomId;

    @Schema(description = "BOM编号（显示用）")
    private String bomNo;

    @Schema(description = "计划数量")
    @ExcelProperty("计划数量")
    private BigDecimal planQuantity;

    @Schema(description = "已完工数量")
    @ExcelProperty("已完工数量")
    private BigDecimal completedQuantity;

    @Schema(description = "仓库编号")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "计划开始日期")
    @ExcelProperty("计划开始日期")
    private LocalDate planStartDate;

    @Schema(description = "计划结束日期")
    @ExcelProperty("计划结束日期")
    private LocalDate planEndDate;

    @Schema(description = "状态")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "来源类型：0-手动 1-销售订单自动")
    private Integer sourceType;

    @Schema(description = "来源ID")
    private Long sourceId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "工单物料明细")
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
        private BigDecimal requiredQuantity;
        @Schema(description = "已领料数量")
        private BigDecimal pickedQuantity;
        @Schema(description = "单位编号")
        private Long unitId;
    }

}
