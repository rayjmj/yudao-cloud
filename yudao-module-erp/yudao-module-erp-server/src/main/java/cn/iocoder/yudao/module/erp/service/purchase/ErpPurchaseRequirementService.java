package cn.iocoder.yudao.module.erp.service.purchase;

import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseRequirementDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockDO;
import cn.iocoder.yudao.module.erp.dal.mysql.purchase.ErpPurchaseRequirementMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.stock.ErpStockMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class ErpPurchaseRequirementService {

    @Resource
    private ErpPurchaseRequirementMapper requirementMapper;
    @Resource
    private ErpStockMapper stockMapper;
    @Resource
    private ErpNoRedisDAO noRedisDAO;

    /**
     * 生成采购需求（定时任务调用）
     */
    public void generateRequirements() {
        List<ErpStockDO> stocks = stockMapper.selectList();
        for (ErpStockDO stock : stocks) {
            BigDecimal safetyStock = BigDecimal.ZERO;
            if (stock.getCount().compareTo(safetyStock) <= 0) {
                BigDecimal suggestedQty = safetyStock.multiply(BigDecimal.valueOf(2)).subtract(stock.getCount());
                if (suggestedQty.compareTo(BigDecimal.ZERO) > 0) {
                    createRequirement(stock.getProductId(), stock.getWarehouseId(), suggestedQty,
                            stock.getCount(), safetyStock, LocalDate.now().plusDays(7), 2, null);
                }
            }
        }
    }

    /**
     * 从销售订单创建采购需求（库存不足时）
     *
     * @param saleOrderId 销售订单ID
     * @param productId   产品ID
     * @param shortageQty 缺货数量
     */
    public void createFromSaleOrder(Long saleOrderId, Long productId, BigDecimal shortageQty) {
        createRequirement(productId, null, shortageQty,
                BigDecimal.ZERO, BigDecimal.ZERO, LocalDate.now().plusDays(7), 1, saleOrderId);
        log.info("[createFromSaleOrder][销售订单({})产品({})缺货({})，已生成采购需求]",
                saleOrderId, productId, shortageQty);
    }

    private void createRequirement(Long productId, Long warehouseId, BigDecimal suggestedQty,
                                    BigDecimal currentStock, BigDecimal safetyStock,
                                    LocalDate requiredDate, Integer sourceType, Long sourceId) {
        String no = noRedisDAO.generate(ErpNoRedisDAO.PURCHASE_REQUIREMENT_NO_PREFIX);
        ErpPurchaseRequirementDO requirement = ErpPurchaseRequirementDO.builder()
                .no(no).productId(productId).warehouseId(warehouseId)
                .requiredQuantity(suggestedQty).currentStock(currentStock).safetyStock(safetyStock)
                .suggestedQuantity(suggestedQty).requiredDate(requiredDate)
                .sourceType(sourceType).sourceId(sourceId).status(0).build();
        requirementMapper.insert(requirement);
    }

}
