package cn.iocoder.yudao.module.crm.controller.admin.dealer.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "项目报备分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class CrmDealerProjectFilingPageReqVO extends PageParam {

    @Schema(description = "经销商ID")
    private Long dealerId;

    @Schema(description = "状态")
    private Integer status;
}
