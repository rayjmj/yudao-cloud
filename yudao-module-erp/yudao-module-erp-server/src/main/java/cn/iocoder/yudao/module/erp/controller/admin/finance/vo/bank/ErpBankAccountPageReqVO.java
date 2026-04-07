package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - ERP 银行账户分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpBankAccountPageReqVO extends PageParam {

    @Schema(description = "银行户名", example = "基本户")
    private String bankAccountName;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
