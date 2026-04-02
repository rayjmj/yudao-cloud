package cn.iocoder.yudao.module.crm.controller.admin.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 试戴片库存新增/修改 Request VO")
@Data
public class MarketingDemoStockSaveReqVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;

    @Schema(description = "参数规格（BC/DIA/Power，JSON）")
    private String specParams;

    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer quantity;

    @Schema(description = "存放位置类型：1-公司 2-已铺到医院")
    private Integer locationType;

    @Schema(description = "铺货到的医院")
    private Long customerId;

}
