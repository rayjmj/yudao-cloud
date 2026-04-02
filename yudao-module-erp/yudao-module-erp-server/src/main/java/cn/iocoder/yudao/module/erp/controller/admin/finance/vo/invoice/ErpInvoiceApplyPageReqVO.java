package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - ERP 开票申请分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ErpInvoiceApplyPageReqVO extends PageParam {

    @Schema(description = "申请单号", example = "APPLY20240101")
    private String applyNo;

    @Schema(description = "申请类型", example = "1")
    private Integer applyType;

    @Schema(description = "状态", example = "10")
    private Integer status;
}
