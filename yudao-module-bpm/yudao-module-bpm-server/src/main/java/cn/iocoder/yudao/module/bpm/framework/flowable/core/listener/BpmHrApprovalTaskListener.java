package cn.iocoder.yudao.module.bpm.framework.flowable.core.listener;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.TaskListener;
import org.flowable.task.service.delegate.DelegateTask;
import org.springframework.stereotype.Component;

/**
 * HR人事审批流程的任务监听器
 */
@Component("bpmHrApprovalTaskListener")
@Slf4j
public class BpmHrApprovalTaskListener implements TaskListener {

    @Override
    public void notify(DelegateTask delegateTask) {
        log.debug("[notify][HR人事审批任务完成 taskId({}) processInstanceId({})]",
                delegateTask.getId(), delegateTask.getProcessInstanceId());
    }
}
