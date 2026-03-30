package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 记账凭证 Response VO")
@Data
public class ErpJournalEntryRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "凭证编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String no;

    @Schema(description = "凭证类型")
    private Integer voucherType;

    @Schema(description = "记账日期")
    private LocalDate postingDate;

    @Schema(description = "会计年度编号")
    private Long fiscalYearId;

    @Schema(description = "会计期间编号")
    private Long fiscalPeriodId;

    @Schema(description = "合计借方")
    private BigDecimal totalDebit;

    @Schema(description = "合计贷方")
    private BigDecimal totalCredit;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "附件URL")
    private String attachmentUrl;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "制单人编号")
    private Long financeUserId;

    @Schema(description = "制单人姓名")
    private String financeUserName;

    @Schema(description = "审核人编号")
    private Long auditorId;

    @Schema(description = "审核人姓名")
    private String auditorName;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "分录明细列表")
    private List<Item> items;

    @Schema(description = "分录明细项")
    @Data
    public static class Item {

        @Schema(description = "编号")
        private Long id;

        @Schema(description = "会计科目编号")
        private Long accountId;

        @Schema(description = "科目编码")
        private String accountCode;

        @Schema(description = "科目名称")
        private String accountName;

        @Schema(description = "借方金额")
        private BigDecimal debitAmount;

        @Schema(description = "贷方金额")
        private BigDecimal creditAmount;

        @Schema(description = "成本中心编号")
        private Long costCenterId;

        @Schema(description = "摘要")
        private String summary;

        @Schema(description = "排序")
        private Integer sort;

    }

}
