package cn.iocoder.yudao.module.erp.service.product;

import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductPricingRuleDO;
import cn.iocoder.yudao.module.erp.dal.mysql.product.ErpProductPricingMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@Validated
public class ErpProductPricingEngineServiceImpl implements ErpProductPricingEngineService {

    @Resource
    private ErpProductPricingMapper productPriceMapper;

    @Override
    public BigDecimal getBestPrice(Long productId, Long customerId, Integer customerLevel, BigDecimal quantity) {
        LocalDateTime now = LocalDateTime.now();
        List<ErpProductPricingRuleDO> validPrices = productPriceMapper.selectValidPrices(
                productId, customerId, customerLevel, quantity, now);

        return validPrices.stream()
                .max(Comparator.comparing(ErpProductPricingRuleDO::getPriority))
                .map(ErpProductPricingRuleDO::getPrice)
                .orElse(null);
    }

}
