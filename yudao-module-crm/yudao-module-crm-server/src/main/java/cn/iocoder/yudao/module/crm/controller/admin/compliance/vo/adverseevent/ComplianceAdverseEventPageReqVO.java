package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.adverseevent;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - CRM 不良事件分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ComplianceAdverseEventPageReqVO extends PageParam {

    @Schema(description = "产品编号", example = "100")
    private Long productId;

    @Schema(description = "严重程度（1-一般 2-严重 3-危急）", example = "2")
    private Integer severity;

    @Schema(description = "来源类型（1-经销商 2-医院）", example = "2")
    private Integer sourceType;

    @Schema(description = "批次号", example = "L001")
    private String batchNo;

    @Schema(description = "事件编号", example = "AE-2025")
    private String eventNo;

}
