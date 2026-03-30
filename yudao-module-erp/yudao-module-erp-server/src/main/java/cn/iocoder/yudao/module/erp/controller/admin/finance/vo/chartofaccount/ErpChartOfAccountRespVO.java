package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.chartofaccount;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 会计科目 Response VO")
@Data
public class ErpChartOfAccountRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "科目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private String accountCode;

    @Schema(description = "科目名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "库存现金")
    private String accountName;

    @Schema(description = "父级科目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Long parentId;

    @Schema(description = "根类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer rootType;

    @Schema(description = "科目类型细分", example = "cash")
    private String accountType;

    @Schema(description = "是否为科目组", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
    private Boolean isGroup;

    @Schema(description = "余额方向", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer balanceDirection;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "排序", example = "1")
    private Integer sort;

    @Schema(description = "备注", example = "现金科目")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "子科目列表")
    private List<ErpChartOfAccountRespVO> children;

}
