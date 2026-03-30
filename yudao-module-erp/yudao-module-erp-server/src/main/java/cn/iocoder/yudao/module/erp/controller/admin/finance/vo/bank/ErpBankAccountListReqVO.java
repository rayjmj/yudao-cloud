package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - ERP 银行账户列表查询 Request VO")
@Data
public class ErpBankAccountListReqVO {

    @Schema(description = "银行渠道编号", example = "1")
    private Long channelId;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
