package cn.iocoder.yudao.module.erp.service.purchase;

import cn.iocoder.yudao.module.erp.controller.admin.purchase.vo.order.ErpPurchaseOrderSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.purchase.ErpPurchaseRequirementDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockDO;
import cn.iocoder.yudao.module.erp.dal.mysql.purchase.ErpPurchaseRequirementMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.stock.ErpStockMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class ErpPurchaseRequirementService {

    /** 采购需求状态 */
    private static final int STATUS_PENDING = 0;
    private static final int STATUS_APPROVED = 2;

    @Resource
    private ErpPurchaseRequirementMapper requirementMapper;
    @Resource
    private ErpStockMapper stockMapper;
    @Resource
    private ErpNoRedisDAO noRedisDAO;
    @Resource
    private ErpProductService productService;
    @Resource
    @Lazy
    private ErpPurchaseOrderService purchaseOrderService;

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

    /**
     * 更新采购需求审批状态（BPM 回调使用）
     * 审批通过时，自动创建采购订单
     *
     * @param id     采购需求ID
     * @param status BPM 流程状态
     */
    public void updateRequirementStatus(Long id, Integer status) {
        ErpPurchaseRequirementDO requirement = requirementMapper.selectById(id);
        if (requirement == null) {
            log.warn("[updateRequirementStatus][采购需求({})不存在]", id);
            return;
        }
        ErpPurchaseRequirementDO updateObj = new ErpPurchaseRequirementDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        requirementMapper.updateById(updateObj);

        // 审批通过时，自动创建采购订单
        if (STATUS_APPROVED == status) {
            autoCreatePurchaseOrder(requirement);
        }
    }

    /**
     * 采购需求审批通过后，自动创建采购订单
     */
    private void autoCreatePurchaseOrder(ErpPurchaseRequirementDO requirement) {
        try {
            ErpProductDO product = productService.getProduct(requirement.getProductId());
            if (product == null) {
                log.warn("[autoCreatePurchaseOrder][采购需求({})产品({})不存在，跳过]",
                        requirement.getId(), requirement.getProductId());
                return;
            }

            ErpPurchaseOrderSaveReqVO createReqVO = new ErpPurchaseOrderSaveReqVO();
            createReqVO.setSupplierId(product.getSupplierId());
            createReqVO.setOrderTime(LocalDateTime.now());
            createReqVO.setRemark("采购需求[" + requirement.getNo() + "]审批通过自动创建");

            ErpPurchaseOrderSaveReqVO.Item item = new ErpPurchaseOrderSaveReqVO.Item();
            item.setProductId(requirement.getProductId());
            item.setProductUnitId(product.getUnitId());
            item.setCount(requirement.getSuggestedQuantity());
            createReqVO.setItems(Collections.singletonList(item));

            // 产品无默认供应商时，无法自动创建采购订单
            if (product.getSupplierId() == null) {
                log.warn("[autoCreatePurchaseOrder][采购需求({})产品({})无默认供应商，需手动创建采购订单]",
                        requirement.getId(), product.getName());
                return;
            }

            Long orderId = purchaseOrderService.createPurchaseOrder(createReqVO);
            // 回写采购订单编号到采购需求
            requirementMapper.updateById(ErpPurchaseRequirementDO.builder()
                    .id(requirement.getId())
                    .purchaseOrderId(orderId)
                    .build());
            log.info("[autoCreatePurchaseOrder][采购需求({})自动创建采购订单({})]",
                    requirement.getId(), orderId);
        } catch (Exception e) {
            log.error("[autoCreatePurchaseOrder][采购需求({})自动创建采购订单失败]",
                    requirement.getId(), e);
        }
    }

}
