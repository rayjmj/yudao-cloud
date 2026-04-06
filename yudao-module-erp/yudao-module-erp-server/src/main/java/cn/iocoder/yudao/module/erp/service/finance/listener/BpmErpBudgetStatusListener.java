package cn.iocoder.yudao.module.erp.service.finance.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.erp.service.finance.ErpBudgetService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * ERP 预算的审批状态监听器
 */
@Component
public class BpmErpBudgetStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "erp_budget";

    @Resource
    private ErpBudgetService budgetService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        budgetService.updateBudgetStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
