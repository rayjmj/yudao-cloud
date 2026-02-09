package cn.iocoder.yudao.module.crm.controller.admin.order.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CRM 订单创建/更新 Request VO")
@Data
public class CrmOrderSaveReqVO {

    @Schema(description = "订单编号", example = "1")
    private Long id;

    @Schema(description = "订单类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "订单类型不能为空")
    private Integer type;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "客户编号不能为空")
    private Long customerId;

    @Schema(description = "联系人编号", example = "2048")
    private Long contactId;

    @Schema(description = "负责人编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "负责人不能为空")
    private Long ownerUserId;

    @Schema(description = "下单日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @NotNull(message = "下单日期不能为空")
    private LocalDateTime orderDate;

    @Schema(description = "交货日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime deliveryDate;

    @Schema(description = "收货地址", example = "北京市朝阳区xxx")
    private String deliveryAddress;

    @Schema(description = "整单折扣(%)", example = "100.00")
    private BigDecimal discountPercent;

    @Schema(description = "物流单号", example = "SF123456789")
    private String logisticsNo;

    @Schema(description = "物流公司", example = "顺丰速运")
    private String logisticsCompany;

    @Schema(description = "备注", example = "备注信息")
    private String remark;

    @Schema(description = "产品列表")
    private List<Product> products;

    @Schema(description = "订单产品")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Product {

        @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        @NotNull(message = "产品编号不能为空")
        private Long productId;

        @Schema(description = "产品单价", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.00")
        @NotNull(message = "产品单价不能为空")
        private BigDecimal productPrice;

        @Schema(description = "订单价格", example = "90.00")
        private BigDecimal orderPrice;

        @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
        @NotNull(message = "数量不能为空")
        private Integer count;

        @Schema(description = "规格型号", example = "M")
        private String specModel;

        @Schema(description = "基弧(BC)", example = "8.6")
        private String bc;

        @Schema(description = "度数(Power)", example = "-3.00")
        private String power;

        @Schema(description = "直径(DIA)", example = "14.2")
        private String dia;

        @Schema(description = "轴向(AXIS)", example = "180")
        private String axis;

        @Schema(description = "散光度(CYL)", example = "-1.25")
        private String cyl;

        @Schema(description = "左右眼", example = "L")
        private String eyeSide;

        @Schema(description = "使用类型", example = "日抛")
        private String useType;

        @Schema(description = "生产厂家", example = "xxx公司")
        private String manufacturer;

        @Schema(description = "批号", example = "20240101")
        private String batchNo;

        @Schema(description = "备注", example = "备注")
        private String remark;

    }

}
