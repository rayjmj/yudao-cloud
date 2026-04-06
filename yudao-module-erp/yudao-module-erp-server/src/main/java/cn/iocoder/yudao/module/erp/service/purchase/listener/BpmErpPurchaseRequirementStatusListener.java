package cn.iocoder.yudao.module.erp.service.purchase.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseRequirementService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * ERP 采购需求的审批状态监听器
 */
@Component
public class BpmErpPurchaseRequirementStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "erp_purchase_requirement";

    @Resource
    private ErpPurchaseRequirementService requirementService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        requirementService.updateRequirementStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
