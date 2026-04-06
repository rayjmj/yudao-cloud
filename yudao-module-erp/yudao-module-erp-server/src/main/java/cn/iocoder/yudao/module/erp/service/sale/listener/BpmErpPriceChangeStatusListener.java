package cn.iocoder.yudao.module.erp.service.sale.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.erp.service.sale.ErpProductPriceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * ERP 产品调价的审批状态监听器
 */
@Component
public class BpmErpPriceChangeStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "erp_price_change";

    @Resource
    private ErpProductPriceService productPriceService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        productPriceService.updateProductPriceStatus(Long.parseLong(businessKey), event.getStatus());
    }
}
