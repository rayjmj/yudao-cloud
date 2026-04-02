package cn.iocoder.yudao.module.bpm.service.oa.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.bpm.service.oa.BpmOaExpenseService;
import cn.iocoder.yudao.module.bpm.service.oa.BpmOaExpenseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * OA 费用报销的审批状态监听器
 */
@Component
public class BpmOAExpenseStatusListener extends BpmProcessInstanceStatusEventListener {

    @Resource
    private BpmOaExpenseService expenseService;

    @Override
    protected String getProcessDefinitionKey() {
        return BpmOaExpenseServiceImpl.PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        expenseService.updateExpenseStatus(Long.parseLong(event.getBusinessKey()), event.getStatus());
    }
}
