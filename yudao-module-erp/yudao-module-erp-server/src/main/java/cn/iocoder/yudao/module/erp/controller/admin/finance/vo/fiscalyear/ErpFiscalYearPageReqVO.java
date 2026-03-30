package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.fiscalyear;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - ERP 会计年度分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpFiscalYearPageReqVO extends PageParam {

    @Schema(description = "会计年度名称", example = "2026")
    private String name;

    @Schema(description = "是否已关闭", example = "false")
    private Boolean closed;

}
