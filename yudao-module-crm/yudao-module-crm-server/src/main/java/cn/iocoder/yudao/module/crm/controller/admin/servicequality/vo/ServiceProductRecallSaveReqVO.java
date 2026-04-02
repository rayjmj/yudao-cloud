package cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "管理后台 - 产品召回新增/修改 Request VO")
@Data
public class ServiceProductRecallSaveReqVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;

    @Schema(description = "召回批次", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "召回批次不能为空")
    private String batchNo;

    @Schema(description = "召回原因", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "召回原因不能为空")
    private String reason;

    @Schema(description = "关联不良事件")
    private Long adverseEventId;

    @Schema(description = "涉及经销商（JSON）")
    private String affectedDealerIds;

    @Schema(description = "涉及医院（JSON）")
    private String affectedCustomerIds;

    @Schema(description = "通知状态：0-未通知 1-已通知")
    private Integer notifyStatus;

    @Schema(description = "应回收数量")
    private Integer recallCount;

    @Schema(description = "已回收数量")
    private Integer returnedCount;

    @Schema(description = "状态：0-进行中 1-已完成")
    private Integer status;

}
