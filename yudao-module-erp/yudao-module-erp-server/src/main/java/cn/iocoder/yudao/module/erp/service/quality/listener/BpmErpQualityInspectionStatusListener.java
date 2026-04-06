package cn.iocoder.yudao.module.erp.service.quality.listener;

import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEventListener;
import cn.iocoder.yudao.module.bpm.enums.task.BpmProcessInstanceStatusEnum;
import cn.iocoder.yudao.module.erp.service.quality.ErpQualityInspectionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * ERP 质检审批的审批状态监听器
 */
@Component
public class BpmErpQualityInspectionStatusListener extends BpmProcessInstanceStatusEventListener {

    public static final String PROCESS_KEY = "erp_quality_inspection";

    @Resource
    private ErpQualityInspectionService inspectionService;

    @Override
    protected String getProcessDefinitionKey() {
        return PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        String businessKey = event.getBusinessKey();
        if (businessKey == null || businessKey.isEmpty()) return;
        Long id = Long.parseLong(businessKey);
        Integer status = event.getStatus();
        if (BpmProcessInstanceStatusEnum.APPROVE.getStatus().equals(status)) {
            // 审批通过 → 更新检验结果为合格(1)
            inspectionService.updateInspectionResult(id, 1);
        } else if (BpmProcessInstanceStatusEnum.REJECT.getStatus().equals(status)) {
            // 审批驳回 → 更新检验结果为不合格(2)
            inspectionService.updateInspectionResult(id, 2);
        }
    }
}
