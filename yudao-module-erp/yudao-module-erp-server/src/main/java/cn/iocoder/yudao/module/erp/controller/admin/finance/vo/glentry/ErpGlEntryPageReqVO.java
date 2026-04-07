package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.glentry;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;

@Schema(description = "管理后台 - ERP 总账分录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpGlEntryPageReqVO extends PageParam {

    @Schema(description = "会计科目编号")
    private Long accountId;

    @Schema(description = "凭证来源类型", example = "journal")
    private String voucherType;

    @Schema(description = "会计年度编号")
    private Long fiscalYearId;

    @Schema(description = "会计期间编号")
    private Long fiscalPeriodId;

    @Schema(description = "过账日期起")
    private LocalDate postingDateStart;

    @Schema(description = "过账日期止")
    private LocalDate postingDateEnd;

}
