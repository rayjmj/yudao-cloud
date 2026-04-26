package cn.iocoder.yudao.module.crm.api.contract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * CRM 合同产品 Response DTO — 供 ERP 补偿机制跨模块获取合同产品明细
 */
@Schema(description = "RPC 服务 - CRM 合同产品 Response DTO")
@Data
public class CrmContractProductRespDTO {

    @Schema(description = "产品编号", example = "1")
    private Long productId;

    @Schema(description = "ERP 产品编号（用于跨模块创建销售订单时定位 ERP 产品）", example = "100")
    private Long erpProductId;

    @Schema(description = "产品单价", example = "100.00")
    private BigDecimal productPrice;

    @Schema(description = "合同价格", example = "95.00")
    private BigDecimal contractPrice;

    @Schema(description = "数量", example = "100")
    private BigDecimal count;

    @Schema(description = "总计价格", example = "9500.00")
    private BigDecimal totalPrice;

}
