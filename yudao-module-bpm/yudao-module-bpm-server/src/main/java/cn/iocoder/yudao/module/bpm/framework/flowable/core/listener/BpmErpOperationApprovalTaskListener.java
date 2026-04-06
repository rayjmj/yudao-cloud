package cn.iocoder.yudao.module.bpm.framework.flowable.core.listener;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.TaskListener;
import org.flowable.task.service.delegate.DelegateTask;
import org.springframework.stereotype.Component;

/**
 * ERP运营审批流程的任务监听器
 */
@Component("bpmErpOperationApprovalTaskListener")
@Slf4j
public class BpmErpOperationApprovalTaskListener implements TaskListener {

    @Override
    public void notify(DelegateTask delegateTask) {
        log.debug("[notify][ERP运营审批任务完成 taskId({}) processInstanceId({})]",
                delegateTask.getId(), delegateTask.getProcessInstanceId());
    }
}
