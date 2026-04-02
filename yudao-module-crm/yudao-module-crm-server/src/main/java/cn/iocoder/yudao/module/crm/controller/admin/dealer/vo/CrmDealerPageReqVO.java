package cn.iocoder.yudao.module.crm.controller.admin.dealer.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "经销商分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class CrmDealerPageReqVO extends PageParam {

    @Schema(description = "经销商名称")
    private String name;

    @Schema(description = "级别")
    private Integer level;

    @Schema(description = "状态")
    private Integer status;
}
