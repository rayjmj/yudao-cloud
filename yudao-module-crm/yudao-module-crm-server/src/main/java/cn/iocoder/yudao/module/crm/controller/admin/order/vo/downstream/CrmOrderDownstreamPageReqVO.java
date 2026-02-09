package cn.iocoder.yudao.module.crm.controller.admin.order.vo.downstream;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CRM 下游订单处理分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CrmOrderDownstreamPageReqVO extends PageParam {

    @Schema(description = "订单编号", example = "DD202401010001")
    private String orderNo;

    @Schema(description = "提交交板状态", example = "1")
    private Integer downstreamStatus;

    @Schema(description = "下游客户", example = "xxx渠道")
    private String downstreamCustomer;

    @Schema(description = "订单类型", example = "普通订单")
    private String orderType;

    @Schema(description = "订单日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] orderDate;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
