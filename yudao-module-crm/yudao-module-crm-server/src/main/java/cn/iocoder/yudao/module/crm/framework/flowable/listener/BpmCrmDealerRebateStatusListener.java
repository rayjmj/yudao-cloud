package cn.iocoder.yudao.module.crm.framework.flowable.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.crm.service.incentive.IncentiveService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * CRM 经销商返利的审批状态监听器
 */
@Component
public class BpmCrmDealerRebateStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "crm_dealer_rebate";

    @Resource
    private IncentiveService incentiveService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        incentiveService.updateRebateStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
