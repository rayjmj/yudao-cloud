package cn.iocoder.yudao.module.erp.service.stock;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.stock.ErpStockPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockDO;

import java.math.BigDecimal;
import java.util.List;

/**
 * ERP 产品库存 Service 接口
 *
 */
public interface ErpStockService {

    /**
     * 获得产品库存
     *
     * @param id 编号
     * @return 库存
     */
    ErpStockDO getStock(Long id);

    /**
     * 基于产品 + 仓库，获得产品库存
     *
     * @param productId 产品编号
     * @param warehouseId 仓库编号
     * @return 产品库存
     */
    ErpStockDO getStock(Long productId, Long warehouseId);

    /**
     * 获得产品库存数量
     *
     * 如果不存在库存记录，则返回 0
     *
     * @param productId 产品编号
     * @return 产品库存数量
     */
    BigDecimal getStockCount(Long productId);

    /**
     * 获得产品库存分页
     *
     * @param pageReqVO 分页查询
     * @return 库存分页
     */
    PageResult<ErpStockDO> getStockPage(ErpStockPageReqVO pageReqVO);

    /**
     * 增量更新产品库存数量
     *
     * @param productId 产品编号
     * @param warehouseId 仓库编号
     * @param count 增量数量：正数，表示增加；负数，表示减少
     * @return 更新后的库存
     */
    BigDecimal updateStockCountIncrement(Long productId, Long warehouseId, BigDecimal count);

    /**
     * 获得产品在各仓库的库存列表
     *
     * @param productId 产品编号
     * @return 库存列表
     */
    List<ErpStockDO> getStockListByProductId(Long productId);

    /**
     * 获得产品在指定仓库的库存数量
     *
     * @param productId 产品编号
     * @param warehouseId 仓库编号
     * @return 库存数量，不存在返回0
     */
    default BigDecimal getProductStock(Long productId, Long warehouseId) {
        ErpStockDO stock = getStock(productId, warehouseId);
        return stock != null ? stock.getCount() : BigDecimal.ZERO;
    }

    /**
     * 获得产品的可用库存（总库存 - 预留数量）
     *
     * @param productId 产品编号
     * @return 可用库存数量
     */
    BigDecimal getAvailableStockCount(Long productId);

    /**
     * 预留库存（销售订单审批通过时调用）
     *
     * @param productId 产品编号
     * @param count 预留数量
     */
    void reserveStock(Long productId, BigDecimal count);

    /**
     * 释放预留库存（出库完成或订单取消时调用）
     *
     * @param productId 产品编号
     * @param count 释放数量
     */
    void releaseReservedStock(Long productId, BigDecimal count);

}