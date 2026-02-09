package cn.iocoder.yudao.module.crm.controller.admin.order.vo.balance;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 余额流水 Response VO")
@Data
public class CrmBalanceRecordRespVO {

    @Schema(description = "流水ID", example = "1")
    private Long id;

    @Schema(description = "客户ID", example = "1024")
    private Long customerId;

    @Schema(description = "客户名称", example = "张三")
    private String customerName;

    @Schema(description = "本源单据编码", example = "DD202401010001")
    private String sourceNo;

    @Schema(description = "本源单据名称", example = "订单")
    private String sourceName;

    @Schema(description = "流水类型", example = "1")
    private Integer recordType;

    @Schema(description = "更新事项", example = "订单支付")
    private String updateEvent;

    @Schema(description = "变动金额", example = "100.00")
    private BigDecimal amount;

    @Schema(description = "原始余额", example = "1000.00")
    private BigDecimal originalAmount;

    @Schema(description = "变动金额", example = "-100.00")
    private BigDecimal changeAmount;

    @Schema(description = "变动后余额", example = "900.00")
    private BigDecimal balanceAmount;

    @Schema(description = "流水发生时间")
    private LocalDateTime flowTime;

    @Schema(description = "备注", example = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
