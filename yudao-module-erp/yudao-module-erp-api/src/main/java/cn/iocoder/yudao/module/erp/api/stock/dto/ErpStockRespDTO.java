package cn.iocoder.yudao.module.erp.api.stock.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * ERP 库存 Response DTO
 */
@Schema(description = "RPC 服务 - ERP 库存 Response DTO")
@Data
public class ErpStockRespDTO {

    @Schema(description = "库存编号", example = "1")
    private Long id;

    @Schema(description = "产品编号", example = "1")
    private Long productId;

    @Schema(description = "仓库编号", example = "1")
    private Long warehouseId;

    @Schema(description = "库存数量", example = "100.00")
    private BigDecimal count;

}
