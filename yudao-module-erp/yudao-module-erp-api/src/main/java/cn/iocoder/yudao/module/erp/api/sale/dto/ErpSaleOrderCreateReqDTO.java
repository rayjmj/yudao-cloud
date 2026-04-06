package cn.iocoder.yudao.module.erp.api.sale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ERP 销售订单创建 Request DTO — 供 CRM 合同审批通过后自动创建销售订单
 */
@Schema(description = "RPC 服务 - ERP 销售订单创建 Request DTO")
@Data
public class ErpSaleOrderCreateReqDTO {

    /** 来源类型：手动创建 */
    public static final int SOURCE_TYPE_MANUAL = 1;
    /** 来源类型：合同自动创建 */
    public static final int SOURCE_TYPE_CONTRACT = 2;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "客户编号不能为空")
    private Long customerId;

    @Schema(description = "CRM 合同编号（来源）", example = "100")
    private Long contractId;

    @Schema(description = "来源类型：1-手动 2-合同自动", example = "2")
    private Integer sourceType;

    @Schema(description = "销售员编号", example = "1")
    private Long saleUserId;

    @Schema(description = "下单时间")
    private LocalDateTime orderTime;

    @Schema(description = "备注", example = "合同自动转销售订单")
    private String remark;

    @Schema(description = "订单产品明细列表")
    @NotNull(message = "订单产品明细不能为空")
    private List<Item> items;

    @Data
    public static class Item {

        @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        @NotNull(message = "产品编号不能为空")
        private Long productId;

        @Schema(description = "产品单位编号", example = "1")
        private Long productUnitId;

        @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
        @NotNull(message = "数量不能为空")
        private BigDecimal count;

        @Schema(description = "产品单价", example = "200.00")
        private BigDecimal productPrice;

        @Schema(description = "税率（%）", example = "13")
        private BigDecimal taxPercent;

        @Schema(description = "备注", example = "日抛型")
        private String remark;
    }

}
