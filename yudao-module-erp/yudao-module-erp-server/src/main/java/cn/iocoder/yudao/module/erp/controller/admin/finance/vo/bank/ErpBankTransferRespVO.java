package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 银行转账指令 Response VO")
@Data
public class ErpBankTransferRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "指令编号")
    private String no;

    @Schema(description = "银行渠道编号")
    private Long channelId;

    @Schema(description = "渠道名称")
    private String channelName;

    @Schema(description = "付款银行账户编号")
    private Long bankAccountId;

    @Schema(description = "付款银行账号")
    private String bankAccountNo;

    @Schema(description = "转账类型")
    private Integer transferType;

    @Schema(description = "合计金额")
    private BigDecimal totalAmount;

    @Schema(description = "合计笔数")
    private Integer totalCount;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "银行流水号")
    private String bankSerialNo;

    @Schema(description = "提交时间")
    private LocalDateTime submitTime;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "关联业务类型")
    private String voucherType;

    @Schema(description = "关联业务 ID")
    private Long voucherId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "转账明细列表")
    private List<Item> items;

    @Data
    public static class Item {

        @Schema(description = "编号")
        private Long id;

        @Schema(description = "收款账号")
        private String payeeAccountNo;

        @Schema(description = "收款户名")
        private String payeeName;

        @Schema(description = "收款开户行")
        private String payeeBankName;

        @Schema(description = "收款联行号")
        private String payeeBankCode;

        @Schema(description = "转账金额")
        private BigDecimal amount;

        @Schema(description = "币种")
        private String currency;

        @Schema(description = "用途")
        private String purpose;

        @Schema(description = "状态")
        private Integer status;

        @Schema(description = "银行流水号")
        private String bankSerialNo;

        @Schema(description = "失败原因")
        private String failReason;

    }

}
