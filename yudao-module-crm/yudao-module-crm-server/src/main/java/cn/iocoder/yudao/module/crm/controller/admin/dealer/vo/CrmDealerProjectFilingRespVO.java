package cn.iocoder.yudao.module.crm.controller.admin.dealer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "项目报备 Response VO")
@Data
public class CrmDealerProjectFilingRespVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "报备编号")
    private String filingNo;

    @Schema(description = "经销商ID")
    private Long dealerId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "产品ID")
    private Long productId;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "保护期截止日")
    private LocalDate protectEndDate;

    @Schema(description = "审批状态")
    private Integer auditStatus;

    @Schema(description = "流程实例ID")
    private String processInstanceId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
