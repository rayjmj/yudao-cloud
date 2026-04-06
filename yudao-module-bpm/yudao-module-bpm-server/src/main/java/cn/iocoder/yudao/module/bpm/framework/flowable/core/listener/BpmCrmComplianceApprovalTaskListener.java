package cn.iocoder.yudao.module.bpm.framework.flowable.core.listener;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.TaskListener;
import org.flowable.task.service.delegate.DelegateTask;
import org.springframework.stereotype.Component;

/**
 * CRM合规审批流程的任务监听器
 */
@Component("bpmCrmComplianceApprovalTaskListener")
@Slf4j
public class BpmCrmComplianceApprovalTaskListener implements TaskListener {

    @Override
    public void notify(DelegateTask delegateTask) {
        log.debug("[notify][CRM合规审批任务完成 taskId({}) processInstanceId({})]",
                delegateTask.getId(), delegateTask.getProcessInstanceId());
    }
}
