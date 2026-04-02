package cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 产品召回 Response VO")
@Data
public class ServiceProductRecallRespVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "召回编号")
    private String recallNo;

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "召回批次")
    private String batchNo;

    @Schema(description = "召回原因")
    private String reason;

    @Schema(description = "关联不良事件")
    private Long adverseEventId;

    @Schema(description = "涉及经销商")
    private String affectedDealerIds;

    @Schema(description = "涉及医院")
    private String affectedCustomerIds;

    @Schema(description = "通知状态")
    private Integer notifyStatus;

    @Schema(description = "应回收数量")
    private Integer recallCount;

    @Schema(description = "已回收数量")
    private Integer returnedCount;

    @Schema(description = "回收率")
    private BigDecimal returnRate;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
