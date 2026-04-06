package cn.iocoder.yudao.module.erp.service.sale.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * ERP 销售订单的审批状态监听器
 */
@Component
public class BpmErpSaleOrderStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "erp_sale_order";

    @Resource
    private ErpSaleOrderService saleOrderService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        saleOrderService.updateSaleOrderStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
