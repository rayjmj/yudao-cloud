package cn.iocoder.yudao.module.crm.api.incentive.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 提成汇总 DTO（跨模块 RPC 使用，供 HR 薪资计算消费）
 */
@Data
@Schema(description = "员工提成汇总")
public class CrmCommissionSummaryDTO {

    @Schema(description = "员工 userId")
    private Long userId;

    @Schema(description = "已审核提成总额")
    private BigDecimal approvedCommission;

}
