package cn.iocoder.yudao.module.crm.controller.admin.order.vo.sign;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CRM 订单签收创建/更新 Request VO")
@Data
public class CrmOrderSignSaveReqVO {

    @Schema(description = "签收ID", example = "1")
    private Long id;

    @Schema(description = "订单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "订单编号", example = "DD202401010001")
    private String orderNo;

    @Schema(description = "出库单号", example = "CK202401010001")
    private String outboundNo;

    @Schema(description = "物流单号", example = "SF123456789")
    private String logisticsNo;

    @Schema(description = "发货日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDate signDate;

    @Schema(description = "联系人", example = "张三")
    private String contactName;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactMobile;

    @Schema(description = "收货地址", example = "北京市朝阳区xxx")
    private String deliveryAddress;

    @Schema(description = "签收图片(多个用逗号分隔)", example = "http://xxx.jpg,http://yyy.jpg")
    private String signImages;

    @Schema(description = "签收备注", example = "备注")
    private String signRemark;

}
