package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;

@Schema(description = "管理后台 - ERP 记账凭证分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpJournalEntryPageReqVO extends PageParam {

    @Schema(description = "凭证编号", example = "PZ")
    private String no;

    @Schema(description = "凭证类型", example = "1")
    private Integer voucherType;

    @Schema(description = "状态", example = "10")
    private Integer status;

    @Schema(description = "会计年度编号")
    private Long fiscalYearId;

    @Schema(description = "记账日期开始")
    private LocalDate postingDateStart;

    @Schema(description = "记账日期结束")
    private LocalDate postingDateEnd;

}
