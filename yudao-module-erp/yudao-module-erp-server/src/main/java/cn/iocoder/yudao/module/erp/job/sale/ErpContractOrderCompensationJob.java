package cn.iocoder.yudao.module.erp.job.sale;

import cn.iocoder.yudao.module.erp.service.sale.ErpContractOrderCompensationService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 合同创建订单失败补偿定时任务
 */
@Component
@Slf4j
public class ErpContractOrderCompensationJob {

    @Resource
    private ErpContractOrderCompensationService compensationService;

    @XxlJob("contractOrderCompensationJob")
    public void execute() {
        log.info("[execute][开始处理合同订单补偿]");
        compensationService.processPendingCompensations();
        log.info("[execute][合同订单补偿处理完成]");
    }

}
