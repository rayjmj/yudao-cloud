package cn.iocoder.yudao.module.system.service.hr.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.system.service.hr.HrSalaryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * HR 定薪/调薪的审批状态监听器
 */
@Component
public class BpmHrSalaryAdjustStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "hr_salary_adjust";

    @Resource
    private HrSalaryService salaryService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        Long id = Long.parseLong(businessKey);
        salaryService.updateSalaryAdjustStatus(id, event.getStatus());
    }
}
