package cn.iocoder.yudao.module.crm.controller.admin.order.vo.scan;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CRM 扫码记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CrmScanRecordPageReqVO extends PageParam {

    @Schema(description = "单据编号", example = "SM202401010001")
    private String recordNo;

    @Schema(description = "单据状态", example = "1")
    private Integer recordStatus;

    @Schema(description = "出库渠道", example = "xxx渠道")
    private String outboundChannel;

    @Schema(description = "产品ID", example = "1")
    private Long productId;

    @Schema(description = "商品名称", example = "隐形眼镜")
    private String productName;

    @Schema(description = "扫码类型", example = "1")
    private Integer scanType;

    @Schema(description = "扫码日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDate[] scanDate;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
