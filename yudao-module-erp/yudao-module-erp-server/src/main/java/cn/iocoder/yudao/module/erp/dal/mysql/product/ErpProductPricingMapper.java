package cn.iocoder.yudao.module.erp.dal.mysql.product;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductPricingRuleDO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ErpProductPricingMapper extends BaseMapperX<ErpProductPricingRuleDO> {

    /**
     * 查询匹配条件的有效价格列表（SQL 级过滤，避免全表加载到内存）
     */
    default List<ErpProductPricingRuleDO> selectValidPrices(Long productId, Long customerId,
                                                       Integer customerLevel, BigDecimal quantity,
                                                       LocalDateTime now) {
        QueryWrapper<ErpProductPricingRuleDO> wrapper = new QueryWrapper<>();
        wrapper.eq("product_id", productId)
                .eq("status", 1)
                .and(w -> w.isNull("start_date").or().le("start_date", now))
                .and(w -> w.isNull("end_date").or().ge("end_date", now));

        wrapper.and(w -> {
            if (customerId != null) {
                w.eq("customer_id", customerId);
            }
            if (customerLevel != null) {
                w.or(sub -> sub.isNull("customer_id").eq("customer_level", customerLevel));
            }
            if (quantity != null) {
                w.or(sub -> sub.isNull("customer_id").isNull("customer_level")
                        .le("min_quantity", quantity));
            }
            w.or(sub -> sub.isNull("customer_id").isNull("customer_level").isNull("min_quantity"));
        });

        return selectList(wrapper);
    }

}
