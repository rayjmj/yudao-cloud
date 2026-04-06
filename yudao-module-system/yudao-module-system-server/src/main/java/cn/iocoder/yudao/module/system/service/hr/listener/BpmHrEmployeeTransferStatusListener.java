package cn.iocoder.yudao.module.system.service.hr.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.bpm.enums.task.BpmProcessInstanceStatusEnum;
import cn.iocoder.yudao.module.system.service.hr.HrEmployeeTransferService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * HR 员工异动的审批状态监听器
 */
@Component
public class BpmHrEmployeeTransferStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "hr_employee_transfer";

    @Resource
    private HrEmployeeTransferService transferService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        Long id = Long.parseLong(businessKey);
        Integer status = event.getStatus();
        if (BpmProcessInstanceStatusEnum.APPROVE.getStatus().equals(status)) {
            // 审批通过 → 生效异动（自动更新员工档案）
            transferService.effectTransfer(id);
        } else if (BpmProcessInstanceStatusEnum.REJECT.getStatus().equals(status)) {
            // 驳回
            transferService.updateTransferStatus(id, 3);
        }
    }
}
