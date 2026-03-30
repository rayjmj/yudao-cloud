package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.chartofaccount;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - ERP 会计科目列表查询 Request VO")
@Data
public class ErpChartOfAccountListReqVO {

    @Schema(description = "科目编码", example = "1001")
    private String accountCode;

    @Schema(description = "科目名称", example = "现金")
    private String accountName;

    @Schema(description = "根类型", example = "1")
    private Integer rootType;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
