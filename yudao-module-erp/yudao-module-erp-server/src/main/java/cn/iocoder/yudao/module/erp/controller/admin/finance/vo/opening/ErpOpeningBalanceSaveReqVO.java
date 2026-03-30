package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.opening;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - ERP 期初余额导入 Request VO")
@Data
public class ErpOpeningBalanceSaveReqVO {

    @Schema(description = "会计年度编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "会计年度不能为空")
    private Long fiscalYearId;

    @Schema(description = "期初余额明细")
    @Valid
    private List<Item> items;

    @Data
    public static class Item {

        @Schema(description = "会计科目编号", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "会计科目不能为空")
        private Long accountId;

        @Schema(description = "借方金额")
        private BigDecimal debitAmount;

        @Schema(description = "贷方金额")
        private BigDecimal creditAmount;

    }

}
