package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.opening;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - ERP 期初余额 Response VO")
@Data
public class ErpOpeningBalanceRespVO {

    @Schema(description = "科目编号")
    private Long accountId;

    @Schema(description = "科目编码")
    private String accountCode;

    @Schema(description = "科目名称")
    private String accountName;

    @Schema(description = "根类型")
    private Integer rootType;

    @Schema(description = "借方金额")
    private BigDecimal debitAmount;

    @Schema(description = "贷方金额")
    private BigDecimal creditAmount;

}
