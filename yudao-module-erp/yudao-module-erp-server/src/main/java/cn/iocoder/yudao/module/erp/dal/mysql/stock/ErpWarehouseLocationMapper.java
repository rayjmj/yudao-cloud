package cn.iocoder.yudao.module.erp.dal.mysql.stock;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.location.ErpWarehouseLocationPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpWarehouseLocationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpWarehouseLocationMapper extends BaseMapperX<ErpWarehouseLocationDO> {

    default PageResult<ErpWarehouseLocationDO> selectPage(ErpWarehouseLocationPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpWarehouseLocationDO>()
                .eqIfPresent(ErpWarehouseLocationDO::getWarehouseId, reqVO.getWarehouseId())
                .likeIfPresent(ErpWarehouseLocationDO::getLocationCode, reqVO.getLocationCode())
                .likeIfPresent(ErpWarehouseLocationDO::getLocationName, reqVO.getLocationName())
                .eqIfPresent(ErpWarehouseLocationDO::getAreaCode, reqVO.getAreaCode())
                .eqIfPresent(ErpWarehouseLocationDO::getTemperature, reqVO.getTemperature())
                .eqIfPresent(ErpWarehouseLocationDO::getStatus, reqVO.getStatus())
                .orderByDesc(ErpWarehouseLocationDO::getId));
    }

    default ErpWarehouseLocationDO selectByLocationCode(String locationCode) {
        return selectOne(ErpWarehouseLocationDO::getLocationCode, locationCode);
    }

    default List<ErpWarehouseLocationDO> selectListByWarehouseId(Long warehouseId) {
        return selectList(ErpWarehouseLocationDO::getWarehouseId, warehouseId);
    }

    default List<ErpWarehouseLocationDO> selectListByWarehouseIdAndStatus(Long warehouseId, Integer status) {
        return selectList(new LambdaQueryWrapperX<ErpWarehouseLocationDO>()
                .eq(ErpWarehouseLocationDO::getWarehouseId, warehouseId)
                .eq(ErpWarehouseLocationDO::getStatus, status)
                .orderByAsc(ErpWarehouseLocationDO::getLocationCode));
    }

    default void updateUsedCapacity(Long id, java.math.BigDecimal delta) {
        update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<ErpWarehouseLocationDO>()
                .setSql("used_capacity = IFNULL(used_capacity, 0) + " + delta)
                .eq(ErpWarehouseLocationDO::getId, id));
    }

}
