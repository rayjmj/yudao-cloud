package cn.iocoder.yudao.module.crm.controller.admin.order.vo.returns;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - CRM 退货单 Response VO")
@Data
public class CrmOrderReturnRespVO {

    @Schema(description = "退货ID", example = "1")
    private Long id;

    @Schema(description = "退货单号", example = "TH202401010001")
    private String returnNo;

    @Schema(description = "订单ID", example = "1024")
    private Long orderId;

    @Schema(description = "订单编号", example = "DD202401010001")
    private String orderNo;

    @Schema(description = "退货渠道", example = "线下退货")
    private String returnChannel;

    @Schema(description = "单据分类", example = "普通退货")
    private String returnCategory;

    @Schema(description = "退货日期")
    private LocalDate returnDate;

    @Schema(description = "客户ID", example = "1")
    private Long customerId;

    @Schema(description = "客户名称", example = "张三")
    private String customerName;

    @Schema(description = "退货类型", example = "1")
    private Integer returnType;

    @Schema(description = "退货原因", example = "产品质量问题")
    private String returnReason;

    @Schema(description = "退货金额", example = "1000.00")
    private BigDecimal returnAmount;

    @Schema(description = "单据状态", example = "1")
    private Integer status;

    @Schema(description = "申请人ID", example = "1")
    private Long applyUserId;

    @Schema(description = "申请人名称", example = "李四")
    private String applyUserName;

    @Schema(description = "申请时间")
    private LocalDateTime applyTime;

    @Schema(description = "审核人ID", example = "1")
    private Long auditUserId;

    @Schema(description = "审核人名称", example = "王五")
    private String auditUserName;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "审核备注", example = "同意退货")
    private String auditRemark;

    @Schema(description = "备注", example = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "退货产品列表")
    private List<Product> products;

    @Schema(description = "退货产品")
    @Data
    public static class Product {

        @Schema(description = "明细ID", example = "1")
        private Long id;

        @Schema(description = "订单产品明细ID", example = "1")
        private Long orderProductId;

        @Schema(description = "产品ID", example = "1")
        private Long productId;

        @Schema(description = "产品名称", example = "隐形眼镜")
        private String productName;

        @Schema(description = "产品编号", example = "P001")
        private String productNo;

        @Schema(description = "规格型号", example = "M")
        private String specModel;

        @Schema(description = "退货数量", example = "10")
        private Integer returnCount;

        @Schema(description = "退货单价", example = "100.00")
        private BigDecimal returnPrice;

        @Schema(description = "退货总价", example = "1000.00")
        private BigDecimal returnTotalPrice;

    }

}
