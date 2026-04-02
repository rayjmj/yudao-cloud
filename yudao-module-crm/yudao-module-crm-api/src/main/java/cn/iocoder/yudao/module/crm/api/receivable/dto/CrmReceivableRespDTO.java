package cn.iocoder.yudao.module.crm.api.receivable.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CRM 回款 Response DTO — 供其他模块（如 ERP）跨模块引用
 */
@Schema(description = "RPC 服务 - CRM 回款 Response DTO")
@Data
public class CrmReceivableRespDTO {

    @Schema(description = "回款编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "回款编号", example = "HK20260301001")
    private String no;

    @Schema(description = "客户编号", example = "1")
    private Long customerId;

    @Schema(description = "合同编号", example = "1")
    private Long contractId;

    @Schema(description = "回款金额", example = "50000.00")
    private BigDecimal price;

    @Schema(description = "回款日期")
    private LocalDateTime returnTime;

    @Schema(description = "回款方式", example = "1")
    private Integer returnType;

    @Schema(description = "审批状态", example = "20")
    private Integer auditStatus;

    @Schema(description = "备注", example = "第一期回款")
    private String remark;

}
