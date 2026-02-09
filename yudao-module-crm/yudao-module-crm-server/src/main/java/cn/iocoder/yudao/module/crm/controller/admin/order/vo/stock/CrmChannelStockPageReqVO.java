package cn.iocoder.yudao.module.crm.controller.admin.order.vo.stock;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - CRM 渠道库存分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CrmChannelStockPageReqVO extends PageParam {

    @Schema(description = "渠道ID", example = "1")
    private Long channelId;

    @Schema(description = "渠道名称", example = "xxx渠道")
    private String channelName;

    @Schema(description = "产品ID", example = "1")
    private Long productId;

    @Schema(description = "产品名称", example = "隐形眼镜")
    private String productName;

    @Schema(description = "产品编号", example = "P001")
    private String productNo;

    @Schema(description = "批号", example = "20240101")
    private String batchNo;

}
