package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - ERP 试算平衡表 Response VO")
@Data
public class ErpTrialBalanceRespVO {

    @Schema(description = "科目编号")
    private Long accountId;

    @Schema(description = "科目编码")
    private String accountCode;

    @Schema(description = "科目名称")
    private String accountName;

    @Schema(description = "根类型")
    private Integer rootType;

    @Schema(description = "期初借方")
    private BigDecimal openingDebit;

    @Schema(description = "期初贷方")
    private BigDecimal openingCredit;

    @Schema(description = "本期借方")
    private BigDecimal periodDebit;

    @Schema(description = "本期贷方")
    private BigDecimal periodCredit;

    @Schema(description = "期末借方")
    private BigDecimal closingDebit;

    @Schema(description = "期末贷方")
    private BigDecimal closingCredit;

}
