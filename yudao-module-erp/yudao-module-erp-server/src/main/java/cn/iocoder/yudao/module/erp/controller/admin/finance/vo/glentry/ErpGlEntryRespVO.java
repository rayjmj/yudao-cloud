package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.glentry;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 总账分录 Response VO")
@Data
public class ErpGlEntryRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "过账日期")
    private LocalDate postingDate;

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

    @Schema(description = "凭证来源类型")
    private String voucherType;

    @Schema(description = "凭证来源 ID")
    private Long voucherId;

    @Schema(description = "凭证单号")
    private String voucherNo;

    @Schema(description = "会计年度编号")
    private Long fiscalYearId;

    @Schema(description = "会计期间编号")
    private Long fiscalPeriodId;

    @Schema(description = "成本中心编号")
    private Long costCenterId;

    @Schema(description = "摘要")
    private String remark;

    @Schema(description = "是否红冲分录")
    private Boolean isReversed;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
