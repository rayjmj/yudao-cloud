package cn.iocoder.yudao.module.erp.controller.admin.sale.vo.delivery;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "签收确认 Response VO")
@Data
public class ErpDeliveryConfirmationRespVO {
    @Schema(description = "编号")
    private Long id;
    @Schema(description = "签收确认单号")
    private String confirmationNo;
    @Schema(description = "销售出库单ID")
    private Long saleOutId;
    @Schema(description = "客户ID")
    private Long customerId;
    @Schema(description = "经销商ID")
    private Long dealerId;
    @Schema(description = "签收令牌")
    private String confirmationToken;
    @Schema(description = "签收时间")
    private LocalDateTime confirmTime;
    @Schema(description = "签收方式：1-H5签收 2-销售代确认")
    private Integer confirmMethod;
    @Schema(description = "签收人姓名")
    private String signerName;
    @Schema(description = "签收人电话")
    private String signerPhone;
    @Schema(description = "签收照片")
    private String photoUrls;
    @Schema(description = "账期天数")
    private Integer creditTermDays;
    @Schema(description = "应收日")
    private LocalDate dueDate;
    @Schema(description = "状态：0-待签收 1-已签收 2-已过期")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
