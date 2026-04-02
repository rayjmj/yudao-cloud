package cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 质量投诉 Response VO")
@Data
public class ServiceQualityComplaintRespVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "投诉编号")
    private String complaintNo;

    @Schema(description = "来源")
    private Integer sourceType;

    @Schema(description = "来源ID")
    private Long sourceId;

    @Schema(description = "来源名称")
    private String sourceName;

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "类型")
    private Integer complaintType;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "图片/附件")
    private String fileUrls;

    @Schema(description = "处理结果")
    private Integer handleResult;

    @Schema(description = "关联ERP退货单")
    private Long erpReturnId;

    @Schema(description = "关联ERP赔偿付款单")
    private Long erpPaymentId;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
