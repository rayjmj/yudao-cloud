package cn.iocoder.yudao.module.crm.controller.admin.order.vo.prepayment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CRM 预付款创建/更新 Request VO")
@Data
public class CrmOrderPrepaymentSaveReqVO {

    @Schema(description = "预付款ID", example = "1")
    private Long id;

    @Schema(description = "客户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    @Schema(description = "单据金额类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "单据金额类型不能为空")
    private Integer paymentType;

    @Schema(description = "单据金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "1000.00")
    @NotNull(message = "单据金额不能为空")
    private BigDecimal paymentAmount;

    @Schema(description = "预留前金额", example = "5000.00")
    private BigDecimal advanceAmount;

    @Schema(description = "支付方式", example = "1")
    private Integer paymentMethod;

    @Schema(description = "付款日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDate paymentDate;

    @Schema(description = "支付截图", example = "https://xxx.com/xxx.jpg")
    private String paymentImages;

    @Schema(description = "备注", example = "备注")
    private String remark;

}
