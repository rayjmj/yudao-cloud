package cn.iocoder.yudao.module.crm.framework.flowable.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.crm.service.marketing.MarketingAcademicEventService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * CRM 学术推广活动的审批状态监听器
 */
@Component
public class BpmCrmAcademicEventStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "crm_academic_event";

    @Resource
    private MarketingAcademicEventService academicEventService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        academicEventService.updateEventStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
