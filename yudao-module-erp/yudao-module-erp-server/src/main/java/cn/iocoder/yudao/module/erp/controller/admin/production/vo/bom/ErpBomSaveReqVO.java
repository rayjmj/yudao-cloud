package cn.iocoder.yudao.module.erp.controller.admin.production.vo.bom;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - ERP BOM 新增/修改 Request VO")
@Data
public class ErpBomSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "版本号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "版本号不能为空")
    private String version;

    @Schema(description = "状态：0-禁用 1-启用")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "BOM物料明细")
    @NotNull(message = "BOM物料明细不能为空")
    private List<Item> items;

    @Data
    public static class Item {
        @Schema(description = "明细编号", example = "1")
        private Long id;

        @Schema(description = "物料（产品）编号", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "物料编号不能为空")
        private Long materialId;

        @Schema(description = "用量", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "用量不能为空")
        private BigDecimal quantity;

        @Schema(description = "单位编号")
        private Long unitId;

        @Schema(description = "备注")
        private String remark;
    }

}
