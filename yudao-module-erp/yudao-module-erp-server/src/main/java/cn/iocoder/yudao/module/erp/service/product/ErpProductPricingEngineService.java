package cn.iocoder.yudao.module.erp.service.product;

import java.math.BigDecimal;

public interface ErpProductPricingEngineService {

    /**
     * 获取产品最优价格
     *
     * @param productId 产品ID
     * @param customerId 客户ID
     * @param customerLevel 客户等级
     * @param quantity 数量
     * @return 最优价格
     */
    BigDecimal getBestPrice(Long productId, Long customerId, Integer customerLevel, BigDecimal quantity);

}
