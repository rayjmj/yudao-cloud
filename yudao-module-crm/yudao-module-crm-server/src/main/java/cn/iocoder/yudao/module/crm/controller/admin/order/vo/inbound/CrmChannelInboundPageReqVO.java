package cn.iocoder.yudao.module.crm.controller.admin.order.vo.inbound;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CRM 渠道入库分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CrmChannelInboundPageReqVO extends PageParam {

    @Schema(description = "单据编号", example = "RK202401010001")
    private String inboundNo;

    @Schema(description = "渠道ID", example = "1")
    private Long channelId;

    @Schema(description = "渠道名称", example = "xxx渠道")
    private String channelName;

    @Schema(description = "入库类型", example = "1")
    private Integer inboundType;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "商品名称", example = "隐形眼镜")
    private String productName;

    @Schema(description = "入库日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDate[] inboundDate;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
