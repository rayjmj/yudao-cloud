package cn.iocoder.yudao.module.system.service.hr.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.system.service.hr.HrPerformanceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * HR 绩效评分确认的审批状态监听器
 */
@Component
public class BpmHrPerformanceConfirmStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "hr_performance_confirm";

    @Resource
    private HrPerformanceService performanceService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        Long id = Long.parseLong(businessKey);
        performanceService.updatePerformanceScoreStatus(id, event.getStatus());
    }
}
