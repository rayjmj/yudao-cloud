package cn.iocoder.yudao.module.erp.controller.admin.sale.vo.price;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 产品标准价目 Response VO")
@Data
public class ErpProductPriceRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "价格类型")
    private Integer priceType;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "底价")
    private BigDecimal floorPrice;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
