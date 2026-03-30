package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - ERP 银行转账指令新增/修改 Request VO")
@Data
public class ErpBankTransferSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "银行渠道编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "银行渠道不能为空")
    private Long channelId;

    @Schema(description = "付款银行账户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "付款银行账户不能为空")
    private Long bankAccountId;

    @Schema(description = "转账类型：1-对公 2-对私 3-代发", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "转账类型不能为空")
    private Integer transferType;

    @Schema(description = "关联业务类型", example = "payment")
    private String voucherType;

    @Schema(description = "关联业务 ID", example = "100")
    private Long voucherId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "转账明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "转账明细不能为空")
    private List<Item> items;

    @Data
    public static class Item {

        @Schema(description = "收款账号", requiredMode = Schema.RequiredMode.REQUIRED)
        private String payeeAccountNo;

        @Schema(description = "收款户名", requiredMode = Schema.RequiredMode.REQUIRED)
        private String payeeName;

        @Schema(description = "收款开户行")
        private String payeeBankName;

        @Schema(description = "收款联行号")
        private String payeeBankCode;

        @Schema(description = "转账金额", requiredMode = Schema.RequiredMode.REQUIRED)
        private BigDecimal amount;

        @Schema(description = "币种", example = "CNY")
        private String currency;

        @Schema(description = "用途/附言")
        private String purpose;

        @Schema(description = "排序")
        private Integer sort;

    }

}
