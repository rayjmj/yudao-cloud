package cn.iocoder.yudao.module.crm.controller.admin.marketing.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 试戴片库存分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class MarketingDemoStockPageReqVO extends PageParam {

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "存放位置类型：1-公司 2-已铺到医院")
    private Integer locationType;

    @Schema(description = "铺货到的医院")
    private Long customerId;

}
