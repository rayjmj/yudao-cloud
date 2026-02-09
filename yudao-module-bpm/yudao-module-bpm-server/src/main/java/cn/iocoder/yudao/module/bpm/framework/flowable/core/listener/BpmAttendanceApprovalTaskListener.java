package cn.iocoder.yudao.module.bpm.framework.flowable.core.listener;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.TaskListener;
import org.flowable.task.service.delegate.DelegateTask;
import org.springframework.stereotype.Component;

/**
 * 考勤审批流程的任务监听器：与前端「一键初始化考勤流程」生成的 BPMN 中
 * delegateExpression="${bpmAttendanceApprovalTaskListener}" 对应，Bean 名必须为 bpmAttendanceApprovalTaskListener。
 * <p>
 * 考勤回写（请假/出差/加班/补卡）已由流程实例状态事件完成：
 * {@link cn.iocoder.yudao.module.bpm.service.attendance.listener.BpmAttendanceLeaveTripOvertimeStatusListener}、
 * {@link cn.iocoder.yudao.module.bpm.service.attendance.listener.BpmAttendanceCorrectionStatusListener}，
 * 在流程审批通过（{@link org.flowable.engine.runtime.ProcessInstance} 完成）时触发。
 * 本监听器仅满足 BPMN 中 delegateExpression 的解析，不重复执行回写逻辑。
 * </p>
 */
@Component("bpmAttendanceApprovalTaskListener")
@Slf4j
public class BpmAttendanceApprovalTaskListener implements TaskListener {

    @Override
    public void notify(DelegateTask delegateTask) {
        // 考勤回写由 BpmProcessInstanceStatusEvent 的监听器在流程实例完成时执行，此处不重复处理
        log.debug("[notify][考勤审批任务完成 taskId({}) processInstanceId({})]", delegateTask.getId(), delegateTask.getProcessInstanceId());
    }
}
