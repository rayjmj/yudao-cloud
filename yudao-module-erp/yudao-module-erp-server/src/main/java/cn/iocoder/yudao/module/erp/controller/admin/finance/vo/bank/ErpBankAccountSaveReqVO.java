package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - ERP 银行账户新增/修改 Request VO")
@Data
public class ErpBankAccountSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "关联结算账户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "结算账户不能为空")
    private Long accountId;

    @Schema(description = "关联银行渠道编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "银行渠道不能为空")
    private Long channelId;

    @Schema(description = "银行账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "6225880012345678")
    @NotBlank(message = "银行账号不能为空")
    private String bankAccountNo;

    @Schema(description = "银行户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "XX科技有限公司")
    @NotBlank(message = "银行户名不能为空")
    private String bankAccountName;

    @Schema(description = "开户行名称", example = "招商银行杭州分行")
    private String bankName;

    @Schema(description = "联行号", example = "308331000001")
    private String bankBranchCode;

    @Schema(description = "币种", example = "CNY")
    private String currency;

    @Schema(description = "关联会计科目编号", example = "10")
    private Long chartAccountId;

    @Schema(description = "状态：0-启用 1-停用", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

}
