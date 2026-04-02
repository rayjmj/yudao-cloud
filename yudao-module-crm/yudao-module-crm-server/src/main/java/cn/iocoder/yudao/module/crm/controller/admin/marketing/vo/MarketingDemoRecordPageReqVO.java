package cn.iocoder.yudao.module.crm.controller.admin.marketing.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 样品铺货记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class MarketingDemoRecordPageReqVO extends PageParam {

    @Schema(description = "样品库存编号")
    private Long demoStockId;

    @Schema(description = "医院")
    private Long customerId;

    @Schema(description = "状态：0-在用 1-已归还 2-已转采购 3-遗失")
    private Integer status;

}
