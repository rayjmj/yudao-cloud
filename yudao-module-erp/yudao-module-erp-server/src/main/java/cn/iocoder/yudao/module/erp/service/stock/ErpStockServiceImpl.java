package cn.iocoder.yudao.module.erp.service.stock;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.stock.vo.stock.ErpStockPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockDO;
import cn.iocoder.yudao.module.erp.dal.mysql.stock.ErpStockMapper;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.infra.api.config.ConfigApi;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.STOCK_COUNT_NEGATIVE;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.STOCK_COUNT_NEGATIVE2;

/**
 * ERP 产品库存 Service 实现类
 *
 */
@Service
@Validated
public class ErpStockServiceImpl implements ErpStockService {

    /**
     * 允许库存为负数的配置 key
     *
     * 从 infra 参数配置表读取，值为 "true" 时允许负库存，默认不允许
     */
    private static final String NEGATIVE_STOCK_CONFIG_KEY = "erp.stock.negative-enable";

    @Resource
    private ErpProductService productService;
    @Resource
    private ErpWarehouseService warehouseService;

    @Resource
    private ErpStockMapper stockMapper;

    @Autowired(required = false)
    private ConfigApi configApi;

    /**
     * 读取是否允许负库存配置
     */
    private boolean isNegativeStockEnabled() {
        if (configApi == null) {
            return false;
        }
        try {
            String value = configApi.getConfigValueByKey(NEGATIVE_STOCK_CONFIG_KEY).getCheckedData();
            return "true".equalsIgnoreCase(value);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public ErpStockDO getStock(Long id) {
        return stockMapper.selectById(id);
    }

    @Override
    public ErpStockDO getStock(Long productId, Long warehouseId) {
        return stockMapper.selectByProductIdAndWarehouseId(productId, warehouseId);
    }

    @Override
    public BigDecimal getStockCount(Long productId) {
        BigDecimal count = stockMapper.selectSumByProductId(productId);
        return count != null ? count : BigDecimal.ZERO;
    }

    @Override
    public PageResult<ErpStockDO> getStockPage(ErpStockPageReqVO pageReqVO) {
        return stockMapper.selectPage(pageReqVO);
    }

    @Override
    public BigDecimal updateStockCountIncrement(Long productId, Long warehouseId, BigDecimal count) {
        // 1.1 查询当前库存
        ErpStockDO stock = stockMapper.selectByProductIdAndWarehouseId(productId, warehouseId);
        if (stock == null) {
            stock = new ErpStockDO().setProductId(productId).setWarehouseId(warehouseId).setCount(BigDecimal.ZERO);
            stockMapper.insert(stock);
        }
        // 1.2 校验库存是否充足
        boolean negativeEnabled = isNegativeStockEnabled();
        if (!negativeEnabled && stock.getCount().add(count).compareTo(BigDecimal.ZERO) < 0) {
            throw exception(STOCK_COUNT_NEGATIVE, productService.getProduct(productId).getName(),
                    warehouseService.getWarehouse(warehouseId).getName(), stock.getCount(), count);
        }

        // 2. 库存变更
        int updateCount = stockMapper.updateCountIncrement(stock.getId(), count, negativeEnabled);
        if (updateCount == 0) {
            // 此时不好去查询最新库存，所以直接抛出该提示，不提供具体库存数字
            throw exception(STOCK_COUNT_NEGATIVE2, productService.getProduct(productId).getName(),
                    warehouseService.getWarehouse(warehouseId).getName());
        }

        // 3. 返回最新库存
        return stock.getCount().add(count);
    }

    @Override
    public List<ErpStockDO> getStockListByProductId(Long productId) {
        return stockMapper.selectListByProductId(productId);
    }

    @Override
    public BigDecimal getAvailableStockCount(Long productId) {
        BigDecimal totalCount = stockMapper.selectSumByProductId(productId);
        BigDecimal reservedCount = stockMapper.selectReservedSumByProductId(productId);
        totalCount = totalCount != null ? totalCount : BigDecimal.ZERO;
        reservedCount = reservedCount != null ? reservedCount : BigDecimal.ZERO;
        return totalCount.subtract(reservedCount);
    }

    @Override
    public void reserveStock(Long productId, BigDecimal count) {
        // 从各仓库中找到有库存的记录，累计预留
        List<ErpStockDO> stocks = stockMapper.selectListByProductId(productId);
        BigDecimal remaining = count;
        for (ErpStockDO stock : stocks) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal reserved = stock.getReservedCount() != null ? stock.getReservedCount() : BigDecimal.ZERO;
            BigDecimal available = stock.getCount().subtract(reserved);
            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal toReserve = remaining.min(available);
            stockMapper.updateById(new ErpStockDO().setId(stock.getId())
                    .setReservedCount(reserved.add(toReserve)));
            remaining = remaining.subtract(toReserve);
        }
    }

    @Override
    public void releaseReservedStock(Long productId, BigDecimal count) {
        List<ErpStockDO> stocks = stockMapper.selectListByProductId(productId);
        BigDecimal remaining = count;
        for (ErpStockDO stock : stocks) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal reserved = stock.getReservedCount() != null ? stock.getReservedCount() : BigDecimal.ZERO;
            if (reserved.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal toRelease = remaining.min(reserved);
            stockMapper.updateById(new ErpStockDO().setId(stock.getId())
                    .setReservedCount(reserved.subtract(toRelease)));
            remaining = remaining.subtract(toRelease);
        }
    }

}