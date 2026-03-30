package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - ERP 银行转账指令分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpBankTransferPageReqVO extends PageParam {

    @Schema(description = "指令编号", example = "BT")
    private String no;

    @Schema(description = "银行渠道编号", example = "1")
    private Long channelId;

    @Schema(description = "银行账户编号", example = "1")
    private Long bankAccountId;

    @Schema(description = "转账类型", example = "1")
    private Integer transferType;

    @Schema(description = "状态", example = "10")
    private Integer status;

}
