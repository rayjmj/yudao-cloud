package cn.iocoder.yudao.module.erp.controller.admin.production.vo.workorder;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - ERP 生产工单 分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpWorkOrderPageReqVO extends PageParam {

    @Schema(description = "工单编号")
    private String workOrderNo;

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "来源类型")
    private Integer sourceType;

    @Schema(description = "计划开始日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate planStartDate;

    @Schema(description = "计划结束日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate planEndDate;

}
