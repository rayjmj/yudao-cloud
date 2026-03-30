package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - ERP 资产负债表 Response VO")
@Data
public class ErpBalanceSheetRespVO {

    @Schema(description = "资产类科目")
    private List<Item> assetItems;

    @Schema(description = "负债类科目")
    private List<Item> liabilityItems;

    @Schema(description = "权益类科目")
    private List<Item> equityItems;

    @Schema(description = "资产合计")
    private BigDecimal totalAsset;

    @Schema(description = "负债合计")
    private BigDecimal totalLiability;

    @Schema(description = "权益合计")
    private BigDecimal totalEquity;

    @Schema(description = "负债及权益合计")
    private BigDecimal totalLiabilityAndEquity;

    @Data
    public static class Item {

        @Schema(description = "科目编号")
        private Long accountId;

        @Schema(description = "科目编码")
        private String accountCode;

        @Schema(description = "科目名称")
        private String accountName;

        @Schema(description = "余额")
        private BigDecimal balance;

    }

}
