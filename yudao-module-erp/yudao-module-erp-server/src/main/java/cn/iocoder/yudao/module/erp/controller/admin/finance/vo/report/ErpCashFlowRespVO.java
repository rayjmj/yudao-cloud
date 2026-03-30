package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - ERP 现金流量表 Response VO")
@Data
public class ErpCashFlowRespVO {

    @Schema(description = "经营活动现金流")
    private List<Item> operatingItems;

    @Schema(description = "投资活动现金流")
    private List<Item> investingItems;

    @Schema(description = "筹资活动现金流")
    private List<Item> financingItems;

    @Schema(description = "经营活动现金流净额")
    private BigDecimal netOperating;

    @Schema(description = "投资活动现金流净额")
    private BigDecimal netInvesting;

    @Schema(description = "筹资活动现金流净额")
    private BigDecimal netFinancing;

    @Schema(description = "现金及现金等价物净增加额")
    private BigDecimal netCashFlow;

    @Schema(description = "期初现金余额")
    private BigDecimal openingCash;

    @Schema(description = "期末现金余额")
    private BigDecimal closingCash;

    @Data
    public static class Item {

        @Schema(description = "项目名称")
        private String name;

        @Schema(description = "金额")
        private BigDecimal amount;

    }

}
