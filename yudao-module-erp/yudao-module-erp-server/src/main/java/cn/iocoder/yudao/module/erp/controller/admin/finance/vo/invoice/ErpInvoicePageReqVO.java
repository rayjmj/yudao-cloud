package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - ERP 发票分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ErpInvoicePageReqVO extends PageParam {

    @Schema(description = "发票号", example = "INV20240101")
    private String invoiceNo;

    @Schema(description = "发票类型", example = "1")
    private Integer invoiceType;

    @Schema(description = "状态", example = "10")
    private Integer status;

    @Schema(description = "开票日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] invoiceDate;
}
