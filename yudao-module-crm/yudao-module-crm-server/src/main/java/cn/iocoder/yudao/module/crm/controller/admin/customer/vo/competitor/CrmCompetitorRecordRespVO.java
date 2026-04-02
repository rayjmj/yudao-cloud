package cn.iocoder.yudao.module.crm.controller.admin.customer.vo.competitor;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 竞品动态 Response VO")
@Data
public class CrmCompetitorRecordRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private Long customerId;

    @Schema(description = "客户名称", example = "北京协和医院")
    private String customerName;

    @Schema(description = "科室编号", example = "10")
    private Long departmentId;

    @Schema(description = "科室名称", example = "眼科")
    private String departmentName;

    @Schema(description = "竞品品牌", example = "爱博诺德")
    private String competitorBrand;

    @Schema(description = "竞品产品名称", example = "XXX晶体")
    private String competitorProduct;

    @Schema(description = "事件类型（1-竞品入驻 2-竞品降价 3-竞品学术活动 4-竞品中标 5-其他）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer eventType;

    @Schema(description = "事件内容详情", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(description = "记录日期", example = "2026-03-31")
    private LocalDate recordDate;

    @Schema(description = "记录人用户编号", example = "1")
    private Long recorderId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
