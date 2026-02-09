package cn.iocoder.yudao.module.crm.controller.admin.order.vo.outbound;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CRM 采购出库分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CrmPurchaseOutboundPageReqVO extends PageParam {

    @Schema(description = "单据编号", example = "CK202401010001")
    private String outboundNo;

    @Schema(description = "订单编号", example = "DD202401010001")
    private String orderNo;

    @Schema(description = "渠道ID", example = "1")
    private Long channelId;

    @Schema(description = "渠道名称", example = "xxx渠道")
    private String channelName;

    @Schema(description = "出库类型", example = "1")
    private Integer outboundType;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "商品名称", example = "隐形眼镜")
    private String productName;

    @Schema(description = "出库日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDate[] outboundDate;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
