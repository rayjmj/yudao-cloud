package cn.iocoder.yudao.module.erp.service.stock;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.location.ErpWarehouseLocationPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.location.ErpWarehouseLocationSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpWarehouseLocationDO;
import cn.iocoder.yudao.module.erp.dal.mysql.stock.ErpWarehouseLocationMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
public class ErpWarehouseLocationServiceImpl implements ErpWarehouseLocationService {

    @Resource
    private ErpWarehouseLocationMapper warehouseLocationMapper;

    @Override
    public Long createWarehouseLocation(ErpWarehouseLocationSaveReqVO createReqVO) {
        // 校验库位编码唯一
        if (warehouseLocationMapper.selectByLocationCode(createReqVO.getLocationCode()) != null) {
            throw exception(WAREHOUSE_LOCATION_CODE_DUPLICATE, createReqVO.getLocationCode());
        }
        ErpWarehouseLocationDO location = BeanUtils.toBean(createReqVO, ErpWarehouseLocationDO.class);
        warehouseLocationMapper.insert(location);
        return location.getId();
    }

    @Override
    public void updateWarehouseLocation(ErpWarehouseLocationSaveReqVO updateReqVO) {
        validateWarehouseLocationExists(updateReqVO.getId());
        // 校验库位编码唯一（排除自身）
        ErpWarehouseLocationDO existing = warehouseLocationMapper.selectByLocationCode(updateReqVO.getLocationCode());
        if (existing != null && !existing.getId().equals(updateReqVO.getId())) {
            throw exception(WAREHOUSE_LOCATION_CODE_DUPLICATE, updateReqVO.getLocationCode());
        }
        ErpWarehouseLocationDO updateObj = BeanUtils.toBean(updateReqVO, ErpWarehouseLocationDO.class);
        warehouseLocationMapper.updateById(updateObj);
    }

    @Override
    public void deleteWarehouseLocation(Long id) {
        validateWarehouseLocationExists(id);
        warehouseLocationMapper.deleteById(id);
    }

    @Override
    public ErpWarehouseLocationDO getWarehouseLocation(Long id) {
        return warehouseLocationMapper.selectById(id);
    }

    @Override
    public List<ErpWarehouseLocationDO> getWarehouseLocationList(Collection<Long> ids) {
        return warehouseLocationMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<ErpWarehouseLocationDO> getWarehouseLocationPage(ErpWarehouseLocationPageReqVO pageReqVO) {
        return warehouseLocationMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ErpWarehouseLocationDO> getWarehouseLocationListByWarehouseId(Long warehouseId) {
        return warehouseLocationMapper.selectListByWarehouseIdAndStatus(warehouseId,
                CommonStatusEnum.ENABLE.getStatus());
    }

    @Override
    public void validateLocationCapacity(Long locationId, java.math.BigDecimal addCount) {
        ErpWarehouseLocationDO location = validateWarehouseLocationExists(locationId);
        if (location.getCapacity() == null) {
            return; // 未设置容量限制，不校验
        }
        java.math.BigDecimal usedCapacity = location.getUsedCapacity() != null ? location.getUsedCapacity() : java.math.BigDecimal.ZERO;
        java.math.BigDecimal newUsed = usedCapacity.add(addCount);
        if (newUsed.compareTo(location.getCapacity()) > 0) {
            java.math.BigDecimal remain = location.getCapacity().subtract(usedCapacity);
            throw exception(WAREHOUSE_LOCATION_CAPACITY_EXCEED, location.getLocationCode(), remain, addCount);
        }
    }

    @Override
    public void addLocationUsedCapacity(Long locationId, java.math.BigDecimal count) {
        warehouseLocationMapper.updateUsedCapacity(locationId, count);
    }

    @Override
    public void deductLocationUsedCapacity(Long locationId, java.math.BigDecimal count) {
        warehouseLocationMapper.updateUsedCapacity(locationId, count.negate());
    }

    private ErpWarehouseLocationDO validateWarehouseLocationExists(Long id) {
        ErpWarehouseLocationDO location = warehouseLocationMapper.selectById(id);
        if (location == null) {
            throw exception(WAREHOUSE_LOCATION_NOT_EXISTS);
        }
        return location;
    }

}
