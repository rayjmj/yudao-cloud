package cn.iocoder.yudao.module.crm.controller.admin.order.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - CRM 订单 Response VO")
@Data
public class CrmOrderRespVO {

    @Schema(description = "订单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "DD202401010001")
    private String no;

    @Schema(description = "订单类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer type;

    @Schema(description = "客户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long customerId;

    @Schema(description = "客户名称", example = "张三")
    private String customerName;

    @Schema(description = "联系人ID", example = "2048")
    private Long contactId;

    @Schema(description = "联系人姓名", example = "李四")
    private String contactName;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactMobile;

    @Schema(description = "负责人ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long ownerUserId;

    @Schema(description = "负责人名称", example = "管理员")
    private String ownerUserName;

    @Schema(description = "所属部门", example = "销售部")
    private String ownerUserDeptName;

    @Schema(description = "下单日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime orderDate;

    @Schema(description = "交货日期")
    private LocalDateTime deliveryDate;

    @Schema(description = "收货地址", example = "北京市朝阳区xxx")
    private String deliveryAddress;

    @Schema(description = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "产品总金额", example = "1000.00")
    private BigDecimal totalProductPrice;

    @Schema(description = "整单折扣(%)", example = "100.00")
    private BigDecimal discountPercent;

    @Schema(description = "订单总金额", example = "1000.00")
    private BigDecimal totalPrice;

    @Schema(description = "已付金额", example = "500.00")
    private BigDecimal paidAmount;

    @Schema(description = "未付金额", example = "500.00")
    private BigDecimal unpaidAmount;

    @Schema(description = "物流单号", example = "SF123456789")
    private String logisticsNo;

    @Schema(description = "物流公司", example = "顺丰速运")
    private String logisticsCompany;

    @Schema(description = "审核人ID", example = "1")
    private Long auditUserId;

    @Schema(description = "审核人名称", example = "管理员")
    private String auditUserName;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "备注", example = "备注信息")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "创建人")
    private String creator;

    @Schema(description = "产品列表")
    private List<Product> products;

    @Schema(description = "订单产品")
    @Data
    public static class Product {

        @Schema(description = "明细ID", example = "1")
        private Long id;

        @Schema(description = "产品ID", example = "1")
        private Long productId;

        @Schema(description = "产品名称", example = "隐形眼镜")
        private String productName;

        @Schema(description = "产品编号", example = "P001")
        private String productNo;

        @Schema(description = "产品单位", example = "片")
        private String productUnit;

        @Schema(description = "产品单价", example = "100.00")
        private BigDecimal productPrice;

        @Schema(description = "订单价格", example = "90.00")
        private BigDecimal orderPrice;

        @Schema(description = "数量", example = "10")
        private Integer count;

        @Schema(description = "总价", example = "900.00")
        private BigDecimal totalPrice;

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

        @Schema(description = "订单状态", example = "已发货")
        private String orderStatus;

        @Schema(description = "库存数量", example = "100")
        private Integer stockQuantity;

        @Schema(description = "已发数量", example = "10")
        private Integer deliveredQuantity;

        @Schema(description = "备注", example = "备注")
        private String remark;

    }

}
