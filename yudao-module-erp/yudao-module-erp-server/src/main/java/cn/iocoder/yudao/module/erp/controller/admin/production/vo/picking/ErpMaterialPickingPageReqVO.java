package cn.iocoder.yudao.module.erp.controller.admin.production.vo.picking;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - ERP 领料单 分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpMaterialPickingPageReqVO extends PageParam {

    @Schema(description = "领料单号")
    private String pickingNo;

    @Schema(description = "工单编号")
    private Long workOrderId;

    @Schema(description = "状态")
    private Integer status;

}
