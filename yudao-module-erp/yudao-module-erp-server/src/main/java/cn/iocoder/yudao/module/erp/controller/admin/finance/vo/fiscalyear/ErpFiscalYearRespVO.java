package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.fiscalyear;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 会计年度 Response VO")
@Data
public class ErpFiscalYearRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "会计年度名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026财年")
    private String name;

    @Schema(description = "起始日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate startDate;

    @Schema(description = "结束日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate endDate;

    @Schema(description = "是否已关闭", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean closed;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "会计期间列表")
    private List<Period> periods;

    @Schema(description = "会计期间")
    @Data
    public static class Period {

        @Schema(description = "编号")
        private Long id;

        @Schema(description = "期间名称")
        private String name;

        @Schema(description = "期间序号")
        private Integer periodNo;

        @Schema(description = "起始日期")
        private LocalDate startDate;

        @Schema(description = "结束日期")
        private LocalDate endDate;

        @Schema(description = "是否已关闭")
        private Boolean closed;

    }

}
