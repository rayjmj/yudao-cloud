package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.chartofaccount;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - ERP 会计科目新增/修改 Request VO")
@Data
public class ErpChartOfAccountSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "科目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    @NotEmpty(message = "科目编码不能为空")
    private String accountCode;

    @Schema(description = "科目名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "库存现金")
    @NotEmpty(message = "科目名称不能为空")
    private String accountName;

    @Schema(description = "父级科目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "父级科目不能为空")
    private Long parentId;

    @Schema(description = "根类型：1-资产 2-负债 3-共同 4-权益 5-成本 6-损益", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "根类型不能为空")
    private Integer rootType;

    @Schema(description = "科目类型细分", example = "cash")
    private String accountType;

    @Schema(description = "是否为科目组", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
    @NotNull(message = "是否为科目组不能为空")
    private Boolean isGroup;

    @Schema(description = "余额方向：1-借方 2-贷方", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "余额方向不能为空")
    private Integer balanceDirection;

    @Schema(description = "状态：0-启用 1-停用", example = "0")
    private Integer status;

    @Schema(description = "排序", example = "1")
    private Integer sort;

    @Schema(description = "备注", example = "现金科目")
    private String remark;

}
