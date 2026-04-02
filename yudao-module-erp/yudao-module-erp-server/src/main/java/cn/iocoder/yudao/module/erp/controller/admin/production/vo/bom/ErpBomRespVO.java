package cn.iocoder.yudao.module.erp.controller.admin.production.vo.bom;

import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP BOM Response VO")
@Data
public class ErpBomRespVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "BOM编号")
    @ExcelProperty("BOM编号")
    private String bomNo;

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "产品名称")
    @ExcelProperty("产品名称")
    private String productName;

    @Schema(description = "版本号")
    @ExcelProperty("版本号")
    private String version;

    @Schema(description = "状态")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "BOM物料明细")
    private List<Item> items;

    @Data
    public static class Item {
        @Schema(description = "明细编号")
        private Long id;
        @Schema(description = "物料编号")
        private Long materialId;
        @Schema(description = "物料名称")
        private String materialName;
        @Schema(description = "用量")
        private BigDecimal quantity;
        @Schema(description = "单位编号")
        private Long unitId;
        @Schema(description = "单位名称")
        private String unitName;
        @Schema(description = "备注")
        private String remark;
    }

}
