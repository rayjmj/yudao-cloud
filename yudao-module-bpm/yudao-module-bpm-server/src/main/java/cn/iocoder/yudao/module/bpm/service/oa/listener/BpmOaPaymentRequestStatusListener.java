package cn.iocoder.yudao.module.bpm.service.oa.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.bpm.service.oa.BpmOaPaymentRequestService;
import cn.iocoder.yudao.module.bpm.service.oa.BpmOaPaymentRequestServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * OA 付款申请的审批状态监听器
 */
@Component
public class BpmOaPaymentRequestStatusListener extends BpmProcessInstanceStatusEventListener {

    @Resource
    private BpmOaPaymentRequestService paymentRequestService;

    @Override
    protected String getProcessDefinitionKey() {
        return BpmOaPaymentRequestServiceImpl.PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        paymentRequestService.updatePaymentRequestStatus(Long.parseLong(event.getBusinessKey()), event.getStatus());
    }
}
