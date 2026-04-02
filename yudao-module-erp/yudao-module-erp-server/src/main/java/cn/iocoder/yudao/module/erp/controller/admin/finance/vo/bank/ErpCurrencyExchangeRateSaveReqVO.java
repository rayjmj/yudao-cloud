package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - ERP 汇率新增/修改 Request VO")
@Data
public class ErpCurrencyExchangeRateSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "源币种", requiredMode = Schema.RequiredMode.REQUIRED, example = "USD")
    @NotBlank(message = "源币种不能为空")
    private String fromCurrency;

    @Schema(description = "目标币种", requiredMode = Schema.RequiredMode.REQUIRED, example = "CNY")
    @NotBlank(message = "目标币种不能为空")
    private String toCurrency;

    @Schema(description = "汇率", requiredMode = Schema.RequiredMode.REQUIRED, example = "7.2500")
    @NotNull(message = "汇率不能为空")
    private BigDecimal exchangeRate;

    @Schema(description = "生效日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-03-31")
    @NotNull(message = "生效日期不能为空")
    private LocalDate effectiveDate;

}
