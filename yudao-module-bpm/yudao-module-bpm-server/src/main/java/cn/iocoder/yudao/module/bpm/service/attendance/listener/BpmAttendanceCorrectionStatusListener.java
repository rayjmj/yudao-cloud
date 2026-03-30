package cn.iocoder.yudao.module.bpm.service.attendance.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.bpm.enums.task.BpmProcessInstanceStatusEnum;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceCorrectionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 考勤补卡审批结果监听器：流程通过时回写补卡状态、写入打卡记录并重算日汇总
 *
 * @see cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceCorrectionService#onApproved
 */
@Component
public class BpmAttendanceCorrectionStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_DEFINITION_KEY = "attendance_correction";

    @Resource
    private BpmAttendanceCorrectionService correctionService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_DEFINITION_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) {
            return;
        }
        Long correctionId;
        try {
            correctionId = Long.parseLong(businessKey);
        } catch (NumberFormatException e) {
            return; // ignore invalid businessKey
        }

        Integer status = event.getStatus();
        if (BpmProcessInstanceStatusEnum.APPROVE.getStatus().equals(status)) {
            correctionService.onApproved(correctionId);
        } else if (BpmProcessInstanceStatusEnum.REJECT.getStatus().equals(status)
                || BpmProcessInstanceStatusEnum.CANCEL.getStatus().equals(status)) {
            // 驳回或取消：更新补卡状态为已拒绝（2）
            correctionService.updateCorrectionStatus(correctionId, 2);
        }
    }
}
