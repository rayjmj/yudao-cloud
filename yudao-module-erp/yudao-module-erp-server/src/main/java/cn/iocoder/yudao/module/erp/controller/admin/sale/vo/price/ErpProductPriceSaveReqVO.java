package cn.iocoder.yudao.module.erp.controller.admin.sale.vo.price;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "管理后台 - ERP 产品标准价目创建/更新 Request VO")
@Data
public class ErpProductPriceSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @NotNull(message = "产品不能为空")
    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;

    @NotNull(message = "价格类型不能为空")
    @Schema(description = "价格类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer priceType;

    @NotNull(message = "价格不能为空")
    @Schema(description = "价格", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal price;

    @Schema(description = "底价")
    private BigDecimal floorPrice;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

}
