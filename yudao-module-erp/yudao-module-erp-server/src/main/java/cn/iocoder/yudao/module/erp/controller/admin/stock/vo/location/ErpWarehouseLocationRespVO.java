package cn.iocoder.yudao.module.erp.controller.admin.stock.vo.location;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 仓库库位 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ErpWarehouseLocationRespVO {

    @Schema(description = "库位编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("库位编号")
    private Long id;

    @Schema(description = "仓库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("仓库编号")
    private Long warehouseId;

    @Schema(description = "仓库名称", example = "主仓库")
    @ExcelProperty("仓库名称")
    private String warehouseName;

    @Schema(description = "库位编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "WH01-A-01-3")
    @ExcelProperty("库位编码")
    private String locationCode;

    @Schema(description = "库位名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "A区1号架3层")
    @ExcelProperty("库位名称")
    private String locationName;

    @Schema(description = "库区编码", example = "A")
    @ExcelProperty("库区编码")
    private String areaCode;

    @Schema(description = "货架编码", example = "01")
    @ExcelProperty("货架编码")
    private String shelfCode;

    @Schema(description = "层数", example = "3")
    @ExcelProperty("层数")
    private Integer level;

    @Schema(description = "温控类型：1-常温 2-阴凉 3-冷藏 4-冷冻", example = "1")
    @ExcelProperty("温控类型")
    private Integer temperature;

    @Schema(description = "最大容量", example = "1000")
    @ExcelProperty("最大容量")
    private BigDecimal capacity;

    @Schema(description = "已占用容量", example = "500")
    @ExcelProperty("已占用容量")
    private BigDecimal usedCapacity;

    @Schema(description = "开启状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @ExcelProperty("开启状态")
    private Integer status;

    @Schema(description = "备注", example = "阴凉区域")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
