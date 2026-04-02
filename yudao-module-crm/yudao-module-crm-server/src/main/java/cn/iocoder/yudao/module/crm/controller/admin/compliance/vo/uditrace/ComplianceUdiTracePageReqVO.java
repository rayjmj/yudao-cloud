package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.uditrace;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - CRM UDI追溯分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ComplianceUdiTracePageReqVO extends PageParam {

    @Schema(description = "产品编号", example = "100")
    private Long productId;

    @Schema(description = "UDI码", example = "(01)0690")
    private String udiCode;

    @Schema(description = "批次号", example = "L001")
    private String batchNo;

    @Schema(description = "追溯状态（1-在库 2-已出库 3-已到院 4-已召回）", example = "1")
    private Integer traceStatus;

    @Schema(description = "医院客户编号", example = "400")
    private Long customerId;

}
