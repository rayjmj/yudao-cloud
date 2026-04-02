package cn.iocoder.yudao.module.crm.controller.admin.dealer.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - CRM 经销商价格政策分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CrmDealerPricePolicyPageReqVO extends PageParam {

    @Schema(description = "经销商编号", example = "200")
    private Long dealerId;

    @Schema(description = "产品编号", example = "300")
    private Long productId;

}
