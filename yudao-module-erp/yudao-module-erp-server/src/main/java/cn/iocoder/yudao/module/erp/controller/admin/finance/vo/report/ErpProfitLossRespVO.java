package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - ERP 利润表 Response VO")
@Data
public class ErpProfitLossRespVO {

    @Schema(description = "收入类科目明细")
    private List<Item> incomeItems;

    @Schema(description = "费用类科目明细")
    private List<Item> expenseItems;

    @Schema(description = "营业收入合计")
    private BigDecimal totalIncome;

    @Schema(description = "营业成本合计")
    private BigDecimal totalCost;

    @Schema(description = "营业费用合计")
    private BigDecimal totalExpense;

    @Schema(description = "营业利润")
    private BigDecimal operatingProfit;

    @Schema(description = "利润总额")
    private BigDecimal totalProfit;

    @Schema(description = "净利润")
    private BigDecimal netProfit;

    @Data
    public static class Item {

        @Schema(description = "科目编号")
        private Long accountId;

        @Schema(description = "科目编码")
        private String accountCode;

        @Schema(description = "科目名称")
        private String accountName;

        @Schema(description = "科目类型细分")
        private String accountType;

        @Schema(description = "金额")
        private BigDecimal amount;

    }

}
