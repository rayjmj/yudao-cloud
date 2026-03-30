package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;

@Schema(description = "管理后台 - ERP 银行流水分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpBankStatementPageReqVO extends PageParam {

    @Schema(description = "银行账户编号", example = "1")
    private Long bankAccountId;

    @Schema(description = "方向：1-收入 2-支出", example = "1")
    private Integer direction;

    @Schema(description = "对账状态：0-未对账 1-已对账 2-异常", example = "0")
    private Integer reconcileStatus;

    @Schema(description = "交易日期-起始")
    private LocalDate transactionDateStart;

    @Schema(description = "交易日期-结束")
    private LocalDate transactionDateEnd;

}
