package cn.iocoder.yudao.module.erp.service.finance.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.bpm.enums.task.BpmProcessInstanceStatusEnum;
import cn.iocoder.yudao.module.erp.service.finance.ErpInvoiceApplyService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * ERP 开票申请的审批状态监听器
 */
@Component
public class BpmErpInvoiceApplyStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "erp_invoice_apply";

    @Resource
    private ErpInvoiceApplyService invoiceApplyService;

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
            invoiceApplyService.auditApply(id, true);
        } else if (BpmProcessInstanceStatusEnum.REJECT.getStatus().equals(status)) {
            invoiceApplyService.auditApply(id, false);
        }
    }
}
