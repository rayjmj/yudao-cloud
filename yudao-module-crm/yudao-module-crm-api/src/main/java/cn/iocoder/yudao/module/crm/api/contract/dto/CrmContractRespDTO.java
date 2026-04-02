package cn.iocoder.yudao.module.crm.api.contract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CRM 合同 Response DTO — 供其他模块（如 ERP）跨模块引用
 */
@Schema(description = "RPC 服务 - CRM 合同 Response DTO")
@Data
public class CrmContractRespDTO {

    @Schema(description = "合同编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "合同名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026年度隐形眼镜采购合同")
    private String name;

    @Schema(description = "合同编号", example = "HT20260301001")
    private String no;

    @Schema(description = "客户编号", example = "1")
    private Long customerId;

    @Schema(description = "商机编号", example = "1")
    private Long businessId;

    @Schema(description = "负责人用户编号", example = "1")
    private Long ownerUserId;

    @Schema(description = "审批状态", example = "20")
    private Integer auditStatus;

    @Schema(description = "下单日期")
    private LocalDateTime orderDate;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "产品总金额", example = "100000.00")
    private BigDecimal totalProductPrice;

    @Schema(description = "整单折扣", example = "95.00")
    private BigDecimal discountPercent;

    @Schema(description = "合同总金额", example = "95000.00")
    private BigDecimal totalPrice;

    @Schema(description = "备注", example = "年度框架合同")
    private String remark;

}
