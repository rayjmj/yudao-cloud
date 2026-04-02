package cn.iocoder.yudao.module.erp.dal.mysql.production;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpBomItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpBomItemMapper extends BaseMapperX<ErpBomItemDO> {

    default List<ErpBomItemDO> selectListByBomId(Long bomId) {
        return selectList(ErpBomItemDO::getBomId, bomId);
    }

    default void deleteByBomId(Long bomId) {
        delete(ErpBomItemDO::getBomId, bomId);
    }

}
