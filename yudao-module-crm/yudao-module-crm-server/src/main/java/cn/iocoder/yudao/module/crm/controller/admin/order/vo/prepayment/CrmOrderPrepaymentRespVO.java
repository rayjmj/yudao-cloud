package cn.iocoder.yudao.module.crm.controller.admin.order.vo.prepayment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 预付款 Response VO")
@Data
public class CrmOrderPrepaymentRespVO {

    @Schema(description = "预付款ID", example = "1")
    private Long id;

    @Schema(description = "预付款单号", example = "YF202401010001")
    private String paymentNo;

    @Schema(description = "客户ID", example = "1024")
    private Long customerId;

    @Schema(description = "客户名称", example = "张三")
    private String customerName;

    @Schema(description = "单据金额类型", example = "1")
    private Integer paymentType;

    @Schema(description = "单据金额", example = "1000.00")
    private BigDecimal paymentAmount;

    @Schema(description = "预留前金额", example = "5000.00")
    private BigDecimal advanceAmount;

    @Schema(description = "预留余额", example = "6000.00")
    private BigDecimal remainingAmount;

    @Schema(description = "支付方式", example = "1")
    private Integer paymentMethod;

    @Schema(description = "付款日期")
    private LocalDate paymentDate;

    @Schema(description = "支付截图", example = "https://xxx.com/xxx.jpg")
    private String paymentImages;

    @Schema(description = "单据状态", example = "1")
    private Integer status;

    @Schema(description = "已使用金额", example = "500.00")
    private BigDecimal usedAmount;

    @Schema(description = "余额", example = "500.00")
    private BigDecimal balanceAmount;

    @Schema(description = "确认人ID", example = "1")
    private Long confirmUserId;

    @Schema(description = "确认人名称", example = "李四")
    private String confirmUserName;

    @Schema(description = "确认时间")
    private LocalDateTime confirmTime;

    @Schema(description = "备注", example = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
