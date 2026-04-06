package cn.iocoder.yudao.module.crm.service.dealer.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.crm.service.dealer.CrmDealerProjectFilingService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * CRM 项目报备的审批状态监听器
 */
@Component
public class BpmCrmDealerFilingStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "crm_dealer_filing";

    @Resource
    private CrmDealerProjectFilingService filingService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        filingService.updateFilingStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
