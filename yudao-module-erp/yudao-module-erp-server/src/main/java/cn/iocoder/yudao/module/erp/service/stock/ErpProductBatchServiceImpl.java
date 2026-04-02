package cn.iocoder.yudao.module.erp.service.stock;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.batch.ErpProductBatchPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.batch.ErpProductBatchSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpProductBatchDO;
import cn.iocoder.yudao.module.erp.dal.mysql.stock.ErpProductBatchMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
public class ErpProductBatchServiceImpl implements ErpProductBatchService {

    @Resource
    private ErpProductBatchMapper productBatchMapper;
    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Override
    public Long createProductBatch(ErpProductBatchSaveReqVO createReqVO) {
        // 校验批次号唯一
        if (productBatchMapper.selectByBatchNo(createReqVO.getBatchNo()) != null) {
            throw exception(PRODUCT_BATCH_NO_DUPLICATE, createReqVO.getBatchNo());
        }
        ErpProductBatchDO batch = BeanUtils.toBean(createReqVO, ErpProductBatchDO.class);
        // 默认剩余数量等于总数量
        if (batch.getRemainCount() == null) {
            batch.setRemainCount(batch.getTotalCount());
        }
        productBatchMapper.insert(batch);
        return batch.getId();
    }

    @Override
    public void updateProductBatch(ErpProductBatchSaveReqVO updateReqVO) {
        validateProductBatchExists(updateReqVO.getId());
        // 校验批次号唯一（排除自身）
        ErpProductBatchDO existing = productBatchMapper.selectByBatchNo(updateReqVO.getBatchNo());
        if (existing != null && !existing.getId().equals(updateReqVO.getId())) {
            throw exception(PRODUCT_BATCH_NO_DUPLICATE, updateReqVO.getBatchNo());
        }
        ErpProductBatchDO updateObj = BeanUtils.toBean(updateReqVO, ErpProductBatchDO.class);
        productBatchMapper.updateById(updateObj);
    }

    @Override
    public void deleteProductBatch(Long id) {
        ErpProductBatchDO batch = validateProductBatchExists(id);
        // 有剩余库存的批次不允许删除
        if (batch.getRemainCount() != null && batch.getRemainCount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(PRODUCT_BATCH_DELETE_FAIL_HAS_STOCK, batch.getBatchNo());
        }
        productBatchMapper.deleteById(id);
    }

    @Override
    public ErpProductBatchDO getProductBatch(Long id) {
        return productBatchMapper.selectById(id);
    }

    @Override
    public List<ErpProductBatchDO> getProductBatchList(Collection<Long> ids) {
        return productBatchMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<ErpProductBatchDO> getProductBatchPage(ErpProductBatchPageReqVO pageReqVO) {
        return productBatchMapper.selectPage(pageReqVO);
    }

    @Override
    public ErpProductBatchDO getProductBatchByBatchNo(String batchNo) {
        return productBatchMapper.selectByBatchNo(batchNo);
    }

    @Override
    public List<ErpProductBatchDO> getAvailableBatchesFifo(Long productId) {
        return productBatchMapper.selectAvailableBatchesFifo(productId);
    }

    @Override
    public void deductBatchRemainCount(Long batchId, BigDecimal count) {
        ErpProductBatchDO batch = validateProductBatchExists(batchId);
        if (batch.getStatus() != null && batch.getStatus() == 1) {
            throw exception(PRODUCT_BATCH_LOCKED, batch.getBatchNo());
        }
        BigDecimal newRemain = batch.getRemainCount().subtract(count);
        if (newRemain.compareTo(BigDecimal.ZERO) < 0) {
            throw exception(PRODUCT_BATCH_REMAIN_NOT_ENOUGH, batch.getBatchNo(),
                    batch.getRemainCount(), count);
        }
        ErpProductBatchDO updateObj = new ErpProductBatchDO();
        updateObj.setId(batchId);
        updateObj.setRemainCount(newRemain);
        // 如果剩余为0，标记为已耗尽
        if (newRemain.compareTo(BigDecimal.ZERO) == 0) {
            updateObj.setStatus(2);
        }
        productBatchMapper.updateById(updateObj);
    }

    @Override
    public void addBatchRemainCount(Long batchId, BigDecimal count) {
        ErpProductBatchDO batch = validateProductBatchExists(batchId);
        BigDecimal newRemain = batch.getRemainCount().add(count);
        ErpProductBatchDO updateObj = new ErpProductBatchDO();
        updateObj.setId(batchId);
        updateObj.setRemainCount(newRemain);
        updateObj.setTotalCount(batch.getTotalCount().add(count));
        // 如果状态是已耗尽，恢复为正常
        if (batch.getStatus() != null && batch.getStatus() == 2) {
            updateObj.setStatus(0);
        }
        productBatchMapper.updateById(updateObj);
    }

    @Override
    public void updateBatchStatus(Long id, Integer status) {
        validateProductBatchExists(id);
        ErpProductBatchDO updateObj = new ErpProductBatchDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        productBatchMapper.updateById(updateObj);
    }

    @Override
    public String generateBatchNo() {
        return noRedisDAO.generate(ErpNoRedisDAO.PRODUCT_BATCH_NO_PREFIX);
    }

    @Override
    public List<ErpProductBatchDO> getExpiringBatchList(java.time.LocalDate beforeDate) {
        return productBatchMapper.selectExpiringBatches(beforeDate);
    }

    private ErpProductBatchDO validateProductBatchExists(Long id) {
        ErpProductBatchDO batch = productBatchMapper.selectById(id);
        if (batch == null) {
            throw exception(PRODUCT_BATCH_NOT_EXISTS);
        }
        return batch;
    }

}
