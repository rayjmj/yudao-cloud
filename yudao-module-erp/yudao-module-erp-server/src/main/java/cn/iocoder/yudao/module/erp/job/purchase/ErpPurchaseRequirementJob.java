package cn.iocoder.yudao.module.erp.job.purchase;

import cn.iocoder.yudao.module.erp.service.purchase.ErpPurchaseRequirementService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

@Component
@Slf4j
public class ErpPurchaseRequirementJob {

    @Resource
    private ErpPurchaseRequirementService requirementService;

    @XxlJob("purchaseRequirementJob")
    public void execute() {
        log.info("[execute][开始生成采购需求]");
        requirementService.generateRequirements();
        log.info("[execute][采购需求生成完成]");
    }

}
