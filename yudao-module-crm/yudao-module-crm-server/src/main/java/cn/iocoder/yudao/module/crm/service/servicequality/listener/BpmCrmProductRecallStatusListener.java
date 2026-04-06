package cn.iocoder.yudao.module.crm.service.servicequality.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.crm.service.servicequality.ServiceProductRecallService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * CRM 产品召回的审批状态监听器
 */
@Component
public class BpmCrmProductRecallStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "crm_product_recall";

    @Resource
    private ServiceProductRecallService recallService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        recallService.updateRecallStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
