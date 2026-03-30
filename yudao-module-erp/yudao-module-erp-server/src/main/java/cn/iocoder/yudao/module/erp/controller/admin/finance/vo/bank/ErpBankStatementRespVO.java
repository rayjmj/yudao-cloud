package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 银行流水 Response VO")
@Data
public class ErpBankStatementRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "银行账户编号")
    private Long bankAccountId;

    @Schema(description = "银行账号")
    private String bankAccountNo;

    @Schema(description = "银行户名")
    private String bankAccountName;

    @Schema(description = "交易日期")
    private LocalDate transactionDate;

    @Schema(description = "交易时间")
    private LocalDateTime transactionTime;

    @Schema(description = "银行流水号")
    private String bankSerialNo;

    @Schema(description = "方向：1-收入 2-支出")
    private Integer direction;

    @Schema(description = "交易金额")
    private BigDecimal amount;

    @Schema(description = "交易后余额")
    private BigDecimal balanceAfter;

    @Schema(description = "对方户名")
    private String counterpartyName;

    @Schema(description = "对方账号")
    private String counterpartyAccount;

    @Schema(description = "对方开户行")
    private String counterpartyBank;

    @Schema(description = "用途/摘要")
    private String purpose;

    @Schema(description = "对账状态")
    private Integer reconcileStatus;

    @Schema(description = "匹配的业务类型")
    private String reconcileVoucherType;

    @Schema(description = "匹配的业务 ID")
    private Long reconcileVoucherId;

    @Schema(description = "对账时间")
    private LocalDateTime reconcileTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
