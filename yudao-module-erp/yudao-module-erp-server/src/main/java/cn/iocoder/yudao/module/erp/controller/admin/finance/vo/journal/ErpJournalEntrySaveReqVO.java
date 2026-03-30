package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - ERP 记账凭证新增/修改 Request VO")
@Data
public class ErpJournalEntrySaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "凭证类型：1-记账 2-收款 3-付款 4-转账", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "凭证类型不能为空")
    private Integer voucherType;

    @Schema(description = "记账日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "记账日期不能为空")
    private LocalDate postingDate;

    @Schema(description = "会计年度编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "会计年度不能为空")
    private Long fiscalYearId;

    @Schema(description = "会计期间编号")
    private Long fiscalPeriodId;

    @Schema(description = "附件URL")
    private String attachmentUrl;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "制单人编号")
    private Long financeUserId;

    @Schema(description = "分录明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "分录明细不能为空")
    @Valid
    private List<Item> items;

    @Schema(description = "分录明细项")
    @Data
    public static class Item {

        @Schema(description = "编号（更新时传入）")
        private Long id;

        @Schema(description = "会计科目编号", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "会计科目不能为空")
        private Long accountId;

        @Schema(description = "借方金额", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "借方金额不能为空")
        private BigDecimal debitAmount;

        @Schema(description = "贷方金额", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "贷方金额不能为空")
        private BigDecimal creditAmount;

        @Schema(description = "成本中心编号")
        private Long costCenterId;

        @Schema(description = "摘要")
        private String summary;

        @Schema(description = "排序")
        private Integer sort;

    }

}
