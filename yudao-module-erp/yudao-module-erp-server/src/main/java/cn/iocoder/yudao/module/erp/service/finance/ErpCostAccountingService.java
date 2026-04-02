package cn.iocoder.yudao.module.erp.service.finance;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ERP 成本核算 Service 接口
 */
public interface ErpCostAccountingService {

    /**
     * 计算产品加权平均成本
     *
     * @param productId 产品编号
     * @param endDate   截止日期
     * @return 加权平均单位成本
     */
    BigDecimal calculateWeightedAverageCost(Long productId, LocalDate endDate);

    /**
     * 执行月末成本结转
     * 将已销售产品的库存成本结转到主营业务成本
     *
     * @param fiscalPeriodId 会计期间编号
     * @return 生成的凭证ID
     */
    Long executeCostClosing(Long fiscalPeriodId);

}
