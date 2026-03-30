package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - ERP 银行渠道分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpBankChannelPageReqVO extends PageParam {

    @Schema(description = "渠道名称", example = "招商")
    private String name;

    @Schema(description = "银行编码", example = "CMB")
    private String bankCode;

    @Schema(description = "渠道类型", example = "1")
    private Integer channelType;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
