package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - ERP 账龄分析 Response VO")
@Data
public class ErpAgingRespVO {

    @Schema(description = "科目编号")
    private Long accountId;

    @Schema(description = "科目编码")
    private String accountCode;

    @Schema(description = "科目名称")
    private String accountName;

    @Schema(description = "合计金额")
    private BigDecimal total;

    @Schema(description = "0-30天")
    private BigDecimal current;

    @Schema(description = "31-60天")
    private BigDecimal days31to60;

    @Schema(description = "61-90天")
    private BigDecimal days61to90;

    @Schema(description = "90天以上")
    private BigDecimal over90;

}
