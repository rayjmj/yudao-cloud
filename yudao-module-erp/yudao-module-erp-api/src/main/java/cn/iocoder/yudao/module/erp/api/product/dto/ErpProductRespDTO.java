package cn.iocoder.yudao.module.erp.api.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * ERP 产品 Response DTO — 供其他模块（如 CRM）跨模块引用
 */
@Schema(description = "RPC 服务 - ERP 产品 Response DTO")
@Data
public class ErpProductRespDTO {

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "日用型隐形眼镜")
    private String name;

    @Schema(description = "产品条码", example = "6901234567890")
    private String barCode;

    @Schema(description = "产品分类编号", example = "1")
    private Long categoryId;

    @Schema(description = "单位编号", example = "1")
    private Long unitId;

    @Schema(description = "产品状态", example = "0")
    private Integer status;

    @Schema(description = "产品规格", example = "100ml")
    private String standard;

    @Schema(description = "产品备注", example = "隐形眼镜护理液")
    private String remark;

    @Schema(description = "采购价格", example = "100.00")
    private BigDecimal purchasePrice;

    @Schema(description = "销售价格", example = "200.00")
    private BigDecimal salePrice;

    @Schema(description = "最低价格", example = "150.00")
    private BigDecimal minPrice;

}
