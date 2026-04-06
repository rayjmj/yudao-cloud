package cn.iocoder.yudao.module.erp.service.purchase.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseOrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * ERP 采购订单的审批状态监听器
 */
@Component
public class BpmErpPurchaseOrderStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "erp_purchase_order";

    @Resource
    private ErpPurchaseOrderService purchaseOrderService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        purchaseOrderService.updatePurchaseOrderStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
