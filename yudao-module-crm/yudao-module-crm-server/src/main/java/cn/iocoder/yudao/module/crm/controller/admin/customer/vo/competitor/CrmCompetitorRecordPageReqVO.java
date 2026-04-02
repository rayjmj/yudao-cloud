package cn.iocoder.yudao.module.crm.controller.admin.customer.vo.competitor;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Schema(description = "管理后台 - CRM 竞品动态分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CrmCompetitorRecordPageReqVO extends PageParam {

    @Schema(description = "客户编号", example = "100")
    private Long customerId;

    @Schema(description = "科室编号", example = "10")
    private Long departmentId;

    @Schema(description = "竞品品牌", example = "爱博诺德")
    private String competitorBrand;

    @Schema(description = "事件类型（1-竞品入驻 2-竞品降价 3-竞品学术活动 4-竞品中标 5-其他）", example = "1")
    private Integer eventType;

    @Schema(description = "记录日期（开始）", example = "2026-01-01")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate recordDateStart;

    @Schema(description = "记录日期（结束）", example = "2026-12-31")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate recordDateEnd;

}
