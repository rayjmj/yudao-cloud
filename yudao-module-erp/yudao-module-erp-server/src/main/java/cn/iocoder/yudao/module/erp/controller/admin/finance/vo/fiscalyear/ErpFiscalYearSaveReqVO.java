package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.fiscalyear;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "管理后台 - ERP 会计年度新增/修改 Request VO")
@Data
public class ErpFiscalYearSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "会计年度名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026财年")
    @NotEmpty(message = "会计年度名称不能为空")
    private String name;

    @Schema(description = "起始日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "起始日期不能为空")
    private LocalDate startDate;

    @Schema(description = "结束日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    @Schema(description = "是否自动生成月度期间", example = "true")
    private Boolean autoGeneratePeriods;

}
