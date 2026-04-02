package cn.iocoder.yudao.module.erp.dal.mysql.production;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpMaterialPickingItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpMaterialPickingItemMapper extends BaseMapperX<ErpMaterialPickingItemDO> {

    default List<ErpMaterialPickingItemDO> selectListByPickingId(Long pickingId) {
        return selectList(ErpMaterialPickingItemDO::getPickingId, pickingId);
    }

}
