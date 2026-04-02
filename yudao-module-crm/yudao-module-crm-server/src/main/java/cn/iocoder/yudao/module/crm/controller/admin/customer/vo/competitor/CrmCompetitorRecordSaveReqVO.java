package cn.iocoder.yudao.module.crm.controller.admin.customer.vo.competitor;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Schema(description = "管理后台 - CRM 竞品动态创建/更新 Request VO")
@Data
public class CrmCompetitorRecordSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "客户编号不能为空")
    private Long customerId;

    @Schema(description = "科室编号", example = "10")
    private Long departmentId;

    @Schema(description = "竞品品牌", example = "爱博诺德")
    private String competitorBrand;

    @Schema(description = "竞品产品名称", example = "XXX晶体")
    private String competitorProduct;

    @Schema(description = "事件类型（1-竞品入驻 2-竞品降价 3-竞品学术活动 4-竞品中标 5-其他）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "事件类型不能为空")
    private Integer eventType;

    @Schema(description = "事件内容详情", requiredMode = Schema.RequiredMode.REQUIRED, example = "竞品在XXX医院眼科开始使用")
    @NotBlank(message = "事件内容不能为空")
    private String content;

    @Schema(description = "记录日期", example = "2026-03-31")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate recordDate;

    @Schema(description = "记录人用户编号", example = "1")
    private Long recorderId;

}
