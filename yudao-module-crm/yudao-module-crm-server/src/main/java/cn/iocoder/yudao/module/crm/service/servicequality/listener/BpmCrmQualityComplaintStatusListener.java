package cn.iocoder.yudao.module.crm.service.servicequality.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.crm.service.servicequality.ServiceQualityComplaintService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * CRM 质量投诉处理的审批状态监听器
 */
@Component
public class BpmCrmQualityComplaintStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "crm_quality_complaint";

    @Resource
    private ServiceQualityComplaintService complaintService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        complaintService.updateComplaintStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
