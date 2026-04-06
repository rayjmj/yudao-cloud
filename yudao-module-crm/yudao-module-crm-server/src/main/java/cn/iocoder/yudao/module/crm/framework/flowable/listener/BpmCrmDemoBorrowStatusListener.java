package cn.iocoder.yudao.module.crm.framework.flowable.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.crm.service.marketing.MarketingDemoService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * CRM 样机借用的审批状态监听器
 */
@Component
public class BpmCrmDemoBorrowStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "crm_demo_borrow";

    @Resource
    private MarketingDemoService demoService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        demoService.updateDemoRecordStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
