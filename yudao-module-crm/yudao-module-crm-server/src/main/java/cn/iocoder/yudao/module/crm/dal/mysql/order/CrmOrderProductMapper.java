package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderProductDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 订单产品明细 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmOrderProductMapper extends BaseMapperX<CrmOrderProductDO> {

    default List<CrmOrderProductDO> selectListByOrderId(Long orderId) {
        return selectList(CrmOrderProductDO::getOrderId, orderId);
    }

    default void deleteByOrderId(Long orderId) {
        delete(CrmOrderProductDO::getOrderId, orderId);
    }

    default Long selectCountByOrderId(Long orderId) {
        return selectCount(CrmOrderProductDO::getOrderId, orderId);
    }

    default Long selectCountByProductId(Long productId) {
        return selectCount(CrmOrderProductDO::getProductId, productId);
    }

}
