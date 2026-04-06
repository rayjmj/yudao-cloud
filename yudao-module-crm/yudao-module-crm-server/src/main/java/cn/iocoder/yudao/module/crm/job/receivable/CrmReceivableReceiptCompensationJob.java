package cn.iocoder.yudao.module.crm.job.receivable;

import cn.iocoder.yudao.module.crm.service.receivable.CrmReceivableReceiptCompensationService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * CRM 回款→ERP收款单 补偿定时任务
 */
@Component
@Slf4j
public class CrmReceivableReceiptCompensationJob {

    @Resource
    private CrmReceivableReceiptCompensationService compensationService;

    @XxlJob("receivableReceiptCompensationJob")
    public void execute() {
        log.info("[execute][开始处理回款收款单补偿]");
        compensationService.processPendingCompensations();
        log.info("[execute][回款收款单补偿处理完成]");
    }

}
