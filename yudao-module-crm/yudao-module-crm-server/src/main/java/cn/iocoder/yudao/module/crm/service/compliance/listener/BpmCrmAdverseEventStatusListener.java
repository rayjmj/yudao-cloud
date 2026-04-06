package cn.iocoder.yudao.module.crm.service.compliance.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.crm.service.compliance.ComplianceAdverseEventService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * CRM 不良事件的审批状态监听器
 */
@Component
public class BpmCrmAdverseEventStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "crm_adverse_event";

    @Resource
    private ComplianceAdverseEventService adverseEventService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        adverseEventService.updateAdverseEventStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
