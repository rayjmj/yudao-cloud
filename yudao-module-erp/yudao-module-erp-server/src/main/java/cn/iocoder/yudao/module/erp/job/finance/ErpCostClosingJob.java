package cn.iocoder.yudao.module.erp.job.finance;

import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalPeriodDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpCostAccountingService;
import cn.iocoder.yudao.module.erp.service.finance.ErpFiscalYearService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 月末成本结转定时任务
 *
 * 每月1号凌晨执行，结转上月库存成本到主营业务成本
 */
@Component
@Slf4j
public class ErpCostClosingJob {

    @Resource
    private ErpCostAccountingService costAccountingService;
    @Resource
    private ErpFiscalYearService fiscalYearService;

    @XxlJob("costClosingJob")
    public void execute() {
        log.info("[execute][开始月末成本结转]");

        // 获取上一个会计期间
        ErpFiscalPeriodDO lastPeriod = fiscalYearService.getLastClosablePeriod();
        if (lastPeriod == null) {
            log.info("[execute][无可结转的会计期间]");
            return;
        }

        Long journalId = costAccountingService.executeCostClosing(lastPeriod.getId());
        if (journalId != null) {
            log.info("[execute][成本结转完成，凭证ID={}]", journalId);
        } else {
            log.info("[execute][本期无需结转]");
        }
    }

}
