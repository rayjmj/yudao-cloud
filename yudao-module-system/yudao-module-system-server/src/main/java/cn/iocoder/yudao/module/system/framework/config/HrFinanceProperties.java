package cn.iocoder.yudao.module.system.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * HR 与 ERP 薪酬凭证集成
 */
@ConfigurationProperties(prefix = "yudao.hr.finance")
@Data
public class HrFinanceProperties {

    /**
     * 薪酬发放入账时借方科目（管理费用—薪酬等）在 erp_chart_of_account 中的主键，未配置则跳过自动生成凭证
     */
    private Long payrollDebitAccountId;

}
