package cn.iocoder.yudao.module.erp.dal.mysql.production;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpWorkOrderItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpWorkOrderItemMapper extends BaseMapperX<ErpWorkOrderItemDO> {

    default List<ErpWorkOrderItemDO> selectListByWorkOrderId(Long workOrderId) {
        return selectList(ErpWorkOrderItemDO::getWorkOrderId, workOrderId);
    }

}
