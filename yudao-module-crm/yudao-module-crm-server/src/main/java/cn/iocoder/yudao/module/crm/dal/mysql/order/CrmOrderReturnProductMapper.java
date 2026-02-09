package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderReturnProductDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 退货产品明细 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmOrderReturnProductMapper extends BaseMapperX<CrmOrderReturnProductDO> {

    default List<CrmOrderReturnProductDO> selectListByReturnId(Long returnId) {
        return selectList(CrmOrderReturnProductDO::getReturnId, returnId);
    }

    default void deleteByReturnId(Long returnId) {
        delete(CrmOrderReturnProductDO::getReturnId, returnId);
    }

}
