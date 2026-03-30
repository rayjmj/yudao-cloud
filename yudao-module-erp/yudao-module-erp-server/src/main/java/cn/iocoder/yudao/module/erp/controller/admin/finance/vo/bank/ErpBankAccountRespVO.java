package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 银行账户 Response VO")
@Data
public class ErpBankAccountRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "关联结算账户编号")
    private Long accountId;

    @Schema(description = "结算账户名称")
    private String accountName;

    @Schema(description = "关联银行渠道编号")
    private Long channelId;

    @Schema(description = "银行渠道名称")
    private String channelName;

    @Schema(description = "银行账号")
    private String bankAccountNo;

    @Schema(description = "银行户名")
    private String bankAccountName;

    @Schema(description = "开户行名称")
    private String bankName;

    @Schema(description = "联行号")
    private String bankBranchCode;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "关联会计科目编号")
    private Long chartAccountId;

    @Schema(description = "会计科目名称")
    private String chartAccountName;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "实时余额（从银行查询）")
    private BigDecimal balance;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
