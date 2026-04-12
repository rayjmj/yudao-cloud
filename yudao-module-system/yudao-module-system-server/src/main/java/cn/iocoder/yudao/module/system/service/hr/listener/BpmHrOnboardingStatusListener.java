package cn.iocoder.yudao.module.system.service.hr.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.bpm.enums.task.BpmTaskStatusEnum;
import cn.iocoder.yudao.module.system.service.hr.HrOnboardingService;
import cn.iocoder.yudao.module.system.service.hr.HrOnboardingServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * HR 入职审批的 BPM 流程状态监听器
 *
 * 当入职审批流程完成时（审批通过 / 驳回），回调处理：
 * - 审批通过：自动生成员工档案、更新简历状态为已入职
 * - 审批驳回：更新入职审批状态为已驳回
 */
@Component
@Slf4j
public class BpmHrOnboardingStatusListener extends BpmProcessInstanceStatusEventListener {

    @Resource
    private HrOnboardingService onboardingService;

    @Override
    protected String getProcessDefinitionKey() {
        return HrOnboardingServiceImpl.PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        Long onboardingId = Long.parseLong(event.getBusinessKey());
        Integer status = event.getStatus();
        log.info("[onEvent][入职审批 onboardingId({}) BPM状态变更为({})]", onboardingId, status);

        if (BpmTaskStatusEnum.APPROVE.getStatus().equals(status)) {
            onboardingService.onBpmApproved(onboardingId);
        } else if (BpmTaskStatusEnum.REJECT.getStatus().equals(status)) {
            onboardingService.onBpmRejected(onboardingId);
        }
    }

}
