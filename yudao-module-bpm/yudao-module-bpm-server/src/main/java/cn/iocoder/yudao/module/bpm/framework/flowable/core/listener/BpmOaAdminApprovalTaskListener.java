package cn.iocoder.yudao.module.bpm.framework.flowable.core.listener;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.TaskListener;
import org.flowable.task.service.delegate.DelegateTask;
import org.springframework.stereotype.Component;

/**
 * OA行政审批流程的任务监听器：与前端「一键初始化OA行政流程」生成的 BPMN 中
 * delegateExpression="${bpmOaAdminApprovalTaskListener}" 对应。
 * <p>
 * 实际状态回写由 BpmProcessInstanceStatusEvent 的各监听器完成，
 * 本监听器仅满足 BPMN 中 delegateExpression 的解析。
 */
@Component("bpmOaAdminApprovalTaskListener")
@Slf4j
public class BpmOaAdminApprovalTaskListener implements TaskListener {

    @Override
    public void notify(DelegateTask delegateTask) {
        log.debug("[notify][OA行政审批任务完成 taskId({}) processInstanceId({})]", delegateTask.getId(), delegateTask.getProcessInstanceId());
    }
}
