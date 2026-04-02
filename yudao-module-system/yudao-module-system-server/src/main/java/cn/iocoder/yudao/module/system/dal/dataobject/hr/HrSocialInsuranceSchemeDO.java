package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.math.BigDecimal;

@TableName("hr_social_insurance_scheme")
@KeySequence("hr_social_insurance_scheme_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrSocialInsuranceSchemeDO extends TenantBaseDO {
    @TableId
    private Long id;
    private String name;
    private String city;
    private BigDecimal pensionCompanyRate;
    private BigDecimal pensionPersonalRate;
    private BigDecimal medicalCompanyRate;
    private BigDecimal medicalPersonalRate;
    private BigDecimal unemploymentCompanyRate;
    private BigDecimal unemploymentPersonalRate;
    private BigDecimal injuryCompanyRate;
    private BigDecimal maternityCompanyRate;
    private BigDecimal housingFundCompanyRate;
    private BigDecimal housingFundPersonalRate;
    private BigDecimal baseMin;
    private BigDecimal baseMax;
    private Integer status;
}
