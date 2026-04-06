package cn.iocoder.yudao.module.erp.api.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ERP 收款单创建 Request DTO — 供 CRM 回款联动时使用
 */
@Schema(description = "RPC 服务 - ERP 收款单创建 Request DTO")
@Data
public class ErpFinanceReceiptCreateReqDTO {

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "客户编号不能为空")
    private Long customerId;

    @Schema(description = "CRM 回款编号（来源）", example = "200")
    private Long crmReceivableId;

    @Schema(description = "结算账户编号", example = "1")
    private Long accountId;

    @Schema(description = "收款时间")
    private LocalDateTime receiptTime;

    @Schema(description = "合计金额", example = "50000.00")
    private BigDecimal totalPrice;

    @Schema(description = "备注", example = "CRM回款自动创建收款单")
    private String remark;

    @Schema(description = "收款明细列表")
    private List<Item> items;

    @Data
    public static class Item {

        @Schema(description = "业务单据编号（如销售出库单 ID），与 bizType 对应")
        private Long bizId;

        @Schema(description = "业务类型（如销售订单）", example = "sale_order")
        private String bizType;

        @Schema(description = "业务单号", example = "XS20260301000001")
        private String bizNo;

        @Schema(description = "应收金额", example = "50000.00")
        private BigDecimal receivablePrice;

        @Schema(description = "本次收款金额", example = "50000.00")
        private BigDecimal receiptPrice;

        @Schema(description = "备注", example = "第一期回款")
        private String remark;
    }

}
