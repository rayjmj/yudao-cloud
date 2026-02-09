package cn.iocoder.yudao.module.crm.controller.admin.order.vo.sign;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 订单签收 Response VO")
@Data
public class CrmOrderSignRespVO {

    @Schema(description = "签收ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "订单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long orderId;

    @Schema(description = "订单编号", example = "DD202401010001")
    private String orderNo;

    @Schema(description = "出库单号", example = "CK202401010001")
    private String outboundNo;

    @Schema(description = "物流单号", example = "SF123456789")
    private String logisticsNo;

    @Schema(description = "发货日期")
    private LocalDate signDate;

    @Schema(description = "联系人", example = "张三")
    private String contactName;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactMobile;

    @Schema(description = "收货地址", example = "北京市朝阳区xxx")
    private String deliveryAddress;

    @Schema(description = "签收状态：1-待签收 2-已签收 3-已拒收", example = "1")
    private Integer signStatus;

    @Schema(description = "签收人ID", example = "1")
    private Long signUserId;

    @Schema(description = "签收人名称", example = "李四")
    private String signUserName;

    @Schema(description = "签收时间")
    private LocalDateTime signTime;

    @Schema(description = "签收图片(多个用逗号分隔)", example = "http://xxx.jpg")
    private String signImages;

    @Schema(description = "签收备注", example = "备注")
    private String signRemark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "创建人")
    private String creator;

}
