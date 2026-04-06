package cn.iocoder.yudao.module.system.service.hr.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.system.service.hr.HrRecruitmentService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * HR 招聘需求的审批状态监听器
 */
@Component
public class BpmHrRecruitmentStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "hr_recruitment";

    @Resource
    private HrRecruitmentService recruitmentService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        Long id = Long.parseLong(businessKey);
        recruitmentService.updateDemandStatus(id, event.getStatus());
    }
}
