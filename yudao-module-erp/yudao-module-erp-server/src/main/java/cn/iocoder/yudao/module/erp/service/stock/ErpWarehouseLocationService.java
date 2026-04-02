package cn.iocoder.yudao.module.erp.service.stock;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.location.ErpWarehouseLocationPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.location.ErpWarehouseLocationSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpWarehouseLocationDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;

/**
 * ERP 仓库库位 Service 接口
 */
public interface ErpWarehouseLocationService {

    /**
     * 创建库位
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWarehouseLocation(@Valid ErpWarehouseLocationSaveReqVO createReqVO);

    /**
     * 更新库位
     *
     * @param updateReqVO 更新信息
     */
    void updateWarehouseLocation(@Valid ErpWarehouseLocationSaveReqVO updateReqVO);

    /**
     * 删除库位
     *
     * @param id 编号
     */
    void deleteWarehouseLocation(Long id);

    /**
     * 获得库位
     *
     * @param id 编号
     * @return 库位
     */
    ErpWarehouseLocationDO getWarehouseLocation(Long id);

    /**
     * 获得库位列表
     *
     * @param ids 编号列表
     * @return 库位列表
     */
    List<ErpWarehouseLocationDO> getWarehouseLocationList(Collection<Long> ids);

    /**
     * 获得库位 Map
     *
     * @param ids 编号列表
     * @return 库位 Map
     */
    default Map<Long, ErpWarehouseLocationDO> getWarehouseLocationMap(Collection<Long> ids) {
        return convertMap(getWarehouseLocationList(ids), ErpWarehouseLocationDO::getId);
    }

    /**
     * 获得库位分页
     *
     * @param pageReqVO 分页查询
     * @return 库位分页
     */
    PageResult<ErpWarehouseLocationDO> getWarehouseLocationPage(ErpWarehouseLocationPageReqVO pageReqVO);

    /**
     * 获得仓库下的库位列表（启用状态）
     *
     * @param warehouseId 仓库编号
     * @return 库位列表
     */
    List<ErpWarehouseLocationDO> getWarehouseLocationListByWarehouseId(Long warehouseId);

    /**
     * 校验库位容量（入库时调用）
     *
     * @param locationId 库位编号
     * @param addCount   新增数量
     */
    void validateLocationCapacity(Long locationId, java.math.BigDecimal addCount);

    /**
     * 增加库位已用容量
     *
     * @param locationId 库位编号
     * @param count      数量
     */
    void addLocationUsedCapacity(Long locationId, java.math.BigDecimal count);

    /**
     * 减少库位已用容量
     *
     * @param locationId 库位编号
     * @param count      数量
     */
    void deductLocationUsedCapacity(Long locationId, java.math.BigDecimal count);

}
