package cn.iocoder.yudao.module.crm.controller.admin.order.vo.returns;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CRM 退货单创建/更新 Request VO")
@Data
public class CrmOrderReturnSaveReqVO {

    @Schema(description = "退货ID", example = "1")
    private Long id;

    @Schema(description = "订单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "订单编号", example = "DD202401010001")
    private String orderNo;

    @Schema(description = "退货渠道", example = "线下退货")
    private String returnChannel;

    @Schema(description = "单据分类", example = "普通退货")
    private String returnCategory;

    @Schema(description = "退货日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDate returnDate;

    @Schema(description = "客户ID", example = "1")
    private Long customerId;

    @Schema(description = "退货类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "退货类型不能为空")
    private Integer returnType;

    @Schema(description = "退货原因", example = "产品质量问题")
    private String returnReason;

    @Schema(description = "备注", example = "备注")
    private String remark;

    @Schema(description = "退货产品列表")
    private List<Product> products;

    @Schema(description = "退货产品")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Product {

        @Schema(description = "订单产品明细ID", example = "1")
        private Long orderProductId;

        @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        @NotNull(message = "产品ID不能为空")
        private Long productId;

        @Schema(description = "产品名称", example = "隐形眼镜")
        private String productName;

        @Schema(description = "产品编号", example = "P001")
        private String productNo;

        @Schema(description = "规格型号", example = "M")
        private String specModel;

        @Schema(description = "退货数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
        @NotNull(message = "退货数量不能为空")
        private Integer returnCount;

        @Schema(description = "退货单价", example = "100.00")
        private BigDecimal returnPrice;

    }

}
