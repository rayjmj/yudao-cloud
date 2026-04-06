package cn.iocoder.yudao.module.bpm.service.oa.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.bpm.service.oa.BpmOaSealService;
import cn.iocoder.yudao.module.bpm.service.oa.BpmOaSealServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * OA 用印申请的审批状态监听器
 */
@Component
public class BpmOaSealStatusListener extends BpmProcessInstanceStatusEventListener {

    @Resource
    private BpmOaSealService sealService;

    @Override
    protected String getProcessDefinitionKey() {
        return BpmOaSealServiceImpl.PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        sealService.updateSealStatus(Long.parseLong(event.getBusinessKey()), event.getStatus());
    }
}
