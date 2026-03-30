package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 科目余额表 Response VO")
@Data
public class ErpAccountBalanceRespVO {

    @Schema(description = "科目编号")
    private Long accountId;

    @Schema(description = "科目编码")
    private String accountCode;

    @Schema(description = "科目名称")
    private String accountName;

    @Schema(description = "根类型")
    private Integer rootType;

    @Schema(description = "余额方向")
    private Integer balanceDirection;

    @Schema(description = "借方发生额")
    private BigDecimal totalDebit;

    @Schema(description = "贷方发生额")
    private BigDecimal totalCredit;

    @Schema(description = "余额（借方-贷方）")
    private BigDecimal balance;

    @Schema(description = "余额方向显示（借/贷）")
    private String balanceDirectionDisplay;

}
