package cn.iocoder.yudao.module.erp.dal.mysql.sale;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpDeliveryConfirmationDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpDeliveryConfirmationMapper extends BaseMapperX<ErpDeliveryConfirmationDO> {

    default ErpDeliveryConfirmationDO selectByToken(String token) {
        return selectOne(ErpDeliveryConfirmationDO::getConfirmationToken, token);
    }

    default ErpDeliveryConfirmationDO selectBySaleOutId(Long saleOutId) {
        return selectOne(ErpDeliveryConfirmationDO::getSaleOutId, saleOutId);
    }

    default PageResult<ErpDeliveryConfirmationDO> selectPage(PageParam pageParam, Long customerId, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<ErpDeliveryConfirmationDO>()
                .eqIfPresent(ErpDeliveryConfirmationDO::getCustomerId, customerId)
                .eqIfPresent(ErpDeliveryConfirmationDO::getStatus, status)
                .orderByDesc(ErpDeliveryConfirmationDO::getId));
    }
}
