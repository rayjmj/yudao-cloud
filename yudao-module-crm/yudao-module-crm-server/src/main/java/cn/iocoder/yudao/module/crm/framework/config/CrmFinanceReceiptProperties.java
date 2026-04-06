package cn.iocoder.yudao.module.crm.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * CRM 与 ERP 回款联动配置
 */
@ConfigurationProperties(prefix = "yudao.crm.finance-receipt")
@Data
public class CrmFinanceReceiptProperties {

    /**
     * CRM 回款审批通过后，是否自动将 ERP 收款单审核通过（避免双审）
     */
    private Boolean autoApprove = false;

}
