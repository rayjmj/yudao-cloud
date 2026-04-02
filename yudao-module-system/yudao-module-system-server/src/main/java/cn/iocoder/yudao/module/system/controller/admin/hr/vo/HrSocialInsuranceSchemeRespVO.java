package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "社保方案 Response VO")
@Data
public class HrSocialInsuranceSchemeRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "方案名称")
    private String name;
    @Schema(description = "参保城市")
    private String city;
    @Schema(description = "养老-单位比例")
    private BigDecimal pensionCompanyRate;
    @Schema(description = "养老-个人比例")
    private BigDecimal pensionPersonalRate;
    @Schema(description = "医疗-单位比例")
    private BigDecimal medicalCompanyRate;
    @Schema(description = "医疗-个人比例")
    private BigDecimal medicalPersonalRate;
    @Schema(description = "失业-单位比例")
    private BigDecimal unemploymentCompanyRate;
    @Schema(description = "失业-个人比例")
    private BigDecimal unemploymentPersonalRate;
    @Schema(description = "工伤-单位比例")
    private BigDecimal injuryCompanyRate;
    @Schema(description = "生育-单位比例")
    private BigDecimal maternityCompanyRate;
    @Schema(description = "公积金-单位比例")
    private BigDecimal housingFundCompanyRate;
    @Schema(description = "公积金-个人比例")
    private BigDecimal housingFundPersonalRate;
    @Schema(description = "缴费基数下限")
    private BigDecimal baseMin;
    @Schema(description = "缴费基数上限")
    private BigDecimal baseMax;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
