package cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 质量投诉新增/修改 Request VO")
@Data
public class ServiceQualityComplaintSaveReqVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "来源：1-经销商 2-医院", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer sourceType;

    @Schema(description = "来源ID")
    private Long sourceId;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "类型：1-产品质量 2-包装问题 3-运输损坏", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer complaintType;

    @Schema(description = "问题描述", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "问题描述不能为空")
    private String description;

    @Schema(description = "图片/附件（JSON）")
    private String fileUrls;

    @Schema(description = "处理结果：1-换货 2-退款 3-赔偿 4-无效投诉")
    private Integer handleResult;

    @Schema(description = "关联ERP退货单")
    private Long erpReturnId;

    @Schema(description = "关联ERP赔偿付款单")
    private Long erpPaymentId;

    @Schema(description = "状态：0-待处理 1-处理中 2-已关闭")
    private Integer status;

    @Schema(description = "退货数量（关闭投诉时如需退货，填写退货数量）")
    private BigDecimal returnCount;

    @Schema(description = "退货仓库编号（关闭投诉时如需退货，指定入库仓库）")
    private Long returnWarehouseId;

}
