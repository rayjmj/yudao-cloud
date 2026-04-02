package cn.iocoder.yudao.module.erp.service.stock;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.batch.ErpProductBatchPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.batch.ErpProductBatchSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpProductBatchDO;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;

/**
 * ERP 产品批次 Service 接口
 */
public interface ErpProductBatchService {

    /**
     * 创建产品批次
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProductBatch(@Valid ErpProductBatchSaveReqVO createReqVO);

    /**
     * 更新产品批次
     *
     * @param updateReqVO 更新信息
     */
    void updateProductBatch(@Valid ErpProductBatchSaveReqVO updateReqVO);

    /**
     * 删除产品批次
     *
     * @param id 编号
     */
    void deleteProductBatch(Long id);

    /**
     * 获得产品批次
     *
     * @param id 编号
     * @return 产品批次
     */
    ErpProductBatchDO getProductBatch(Long id);

    /**
     * 获得产品批次列表
     *
     * @param ids 编号列表
     * @return 产品批次列表
     */
    List<ErpProductBatchDO> getProductBatchList(Collection<Long> ids);

    /**
     * 获得产品批次 Map
     *
     * @param ids 编号列表
     * @return 产品批次 Map
     */
    default Map<Long, ErpProductBatchDO> getProductBatchMap(Collection<Long> ids) {
        return convertMap(getProductBatchList(ids), ErpProductBatchDO::getId);
    }

    /**
     * 获得产品批次分页
     *
     * @param pageReqVO 分页查询
     * @return 产品批次分页
     */
    PageResult<ErpProductBatchDO> getProductBatchPage(ErpProductBatchPageReqVO pageReqVO);

    /**
     * 根据批次号获取批次
     *
     * @param batchNo 批次号
     * @return 产品批次
     */
    ErpProductBatchDO getProductBatchByBatchNo(String batchNo);

    /**
     * 获取产品的可用批次列表（FIFO：按有效期升序）
     *
     * @param productId 产品编号
     * @return 批次列表
     */
    List<ErpProductBatchDO> getAvailableBatchesFifo(Long productId);

    /**
     * 扣减批次剩余数量（出库时调用）
     *
     * @param batchId 批次编号
     * @param count   扣减数量（正数）
     */
    void deductBatchRemainCount(Long batchId, BigDecimal count);

    /**
     * 增加批次剩余数量（入库/退货时调用）
     *
     * @param batchId 批次编号
     * @param count   增加数量（正数）
     */
    void addBatchRemainCount(Long batchId, BigDecimal count);

    /**
     * 更新批次状态（锁定/解锁）
     *
     * @param id     批次编号
     * @param status 状态
     */
    void updateBatchStatus(Long id, Integer status);

    /**
     * 生成批次号
     *
     * @return 批次号
     */
    String generateBatchNo();

    /**
     * 获取即将过期的批次列表（用于预警）
     *
     * @param beforeDate 截止日期（查询此日期之前到期的批次）
     * @return 批次列表
     */
    List<ErpProductBatchDO> getExpiringBatchList(java.time.LocalDate beforeDate);

}
