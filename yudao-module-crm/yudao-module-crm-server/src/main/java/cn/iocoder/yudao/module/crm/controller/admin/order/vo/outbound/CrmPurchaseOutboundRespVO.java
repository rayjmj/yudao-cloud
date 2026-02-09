package cn.iocoder.yudao.module.crm.controller.admin.order.vo.outbound;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 采购出库 Response VO")
@Data
public class CrmPurchaseOutboundRespVO {

    @Schema(description = "出库ID", example = "1")
    private Long id;

    @Schema(description = "单据编号", example = "CK202401010001")
    private String outboundNo;

    @Schema(description = "订单ID", example = "1024")
    private Long orderId;

    @Schema(description = "订单编号", example = "DD202401010001")
    private String orderNo;

    @Schema(description = "出库渠道ID", example = "1")
    private Long channelId;

    @Schema(description = "出库渠道名称", example = "渠道A")
    private String channelName;

    @Schema(description = "出库来源名称", example = "订单出库")
    private String outboundSource;

    @Schema(description = "出库类型", example = "1")
    private Integer outboundType;

    @Schema(description = "出库日期")
    private LocalDate outboundDate;

    @Schema(description = "产品ID", example = "1")
    private Long productId;

    @Schema(description = "商品名称", example = "隐形眼镜")
    private String productName;

    @Schema(description = "商品编码", example = "P001")
    private String productNo;

    @Schema(description = "规格型号", example = "日抛")
    private String specModel;

    @Schema(description = "出库数量", example = "50")
    private Integer totalQuantity;

    @Schema(description = "计量单位", example = "片")
    private String productUnit;

    @Schema(description = "在库量", example = "100")
    private Integer stockQuantity;

    @Schema(description = "单据状态", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
