package cn.iocoder.yudao.module.erp.service.production;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.workorder.ErpWorkOrderPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpBomItemDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpMaterialPickingDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpWorkOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpWorkOrderItemDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpSaleOrderItemDO;
import cn.iocoder.yudao.module.erp.dal.mysql.production.ErpWorkOrderItemMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.production.ErpWorkOrderMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.enums.stock.ErpStockRecordBizTypeEnum;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOrderService;
import cn.iocoder.yudao.module.erp.service.stock.ErpStockRecordService;
import cn.iocoder.yudao.module.erp.service.stock.bo.ErpStockRecordCreateReqBO;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
public class ErpWorkOrderServiceImpl implements ErpWorkOrderService {

    /** 工单状态常量 */
    private static final Integer STATUS_DRAFT = 0;       // 草稿
    private static final Integer STATUS_IN_PROGRESS = 1;  // 生产中
    private static final Integer STATUS_COMPLETED = 2;    // 已完工
    private static final Integer STATUS_CANCELLED = 3;    // 已取消

    @Resource
    private ErpWorkOrderMapper workOrderMapper;
    @Resource
    private ErpWorkOrderItemMapper workOrderItemMapper;
    @Resource
    private ErpBomService bomService;
    @Resource
    private ErpNoRedisDAO noRedisDAO;
    @Resource
    private ErpProductService productService;
    @Resource
    @Lazy
    private ErpSaleOrderService saleOrderService;
    @Resource
    private ErpStockRecordService stockRecordService;
    @Resource
    @Lazy
    private ErpMaterialPickingService materialPickingService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createWorkOrder(ErpWorkOrderDO workOrder) {
        String workOrderNo = generateWorkOrderNo();
        workOrder.setWorkOrderNo(workOrderNo);
        workOrderMapper.insert(workOrder);

        List<ErpBomItemDO> bomItems = bomService.getBomItems(workOrder.getBomId());
        for (ErpBomItemDO bomItem : bomItems) {
            BigDecimal requiredQty = bomItem.getQuantity().multiply(workOrder.getPlanQuantity());
            ErpWorkOrderItemDO item = ErpWorkOrderItemDO.builder()
                    .workOrderId(workOrder.getId())
                    .materialId(bomItem.getMaterialId())
                    .requiredQuantity(requiredQty)
                    .pickedQuantity(BigDecimal.ZERO)
                    .unitId(bomItem.getUnitId())
                    .build();
            workOrderItemMapper.insert(item);
        }
        return workOrder.getId();
    }

    @Override
    public void updateWorkOrderStatus(Long id, Integer status) {
        ErpWorkOrderDO workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw exception(WORK_ORDER_NOT_EXISTS);
        }
        // 状态流转校验
        validateStatusTransition(workOrder.getStatus(), status);

        ErpWorkOrderDO updateObj = new ErpWorkOrderDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        workOrderMapper.updateById(updateObj);

        // 工单取消时，反审核所有已审核的领料单，回退已领材料库存
        if (STATUS_CANCELLED.equals(status)) {
            reverseApprovedPickings(id);
        }
    }

    /**
     * 校验工单状态流转是否合法
     * 合法路径：草稿(0)→生产中(1)→已完工(2)，草稿(0)→已取消(3)，生产中(1)→已取消(3)
     */
    private void validateStatusTransition(Integer currentStatus, Integer targetStatus) {
        boolean valid = switch (targetStatus) {
            case 1 -> currentStatus.equals(STATUS_DRAFT);                                          // 草稿→生产中
            case 2 -> currentStatus.equals(1);                                                      // 生产中→已完工
            case 3 -> currentStatus.equals(STATUS_DRAFT) || currentStatus.equals(1);                // 草稿/生产中→已取消
            default -> false;
        };
        if (!valid) {
            throw exception(WORK_ORDER_STATUS_INVALID);
        }
    }

    /**
     * 反审核工单下所有已审核的领料单，回退库存
     */
    private void reverseApprovedPickings(Long workOrderId) {
        List<ErpMaterialPickingDO> approvedPickings =
                materialPickingService.getPickingListByWorkOrderIdAndStatus(workOrderId, 10); // 10=已审核
        if (approvedPickings == null || approvedPickings.isEmpty()) {
            return;
        }
        for (ErpMaterialPickingDO picking : approvedPickings) {
            materialPickingService.updatePickingStatus(picking.getId(), 20); // 20=已反审核，会自动回退库存
        }
    }

    @Override
    public ErpWorkOrderDO getWorkOrder(Long id) {
        return workOrderMapper.selectById(id);
    }

    @Override
    public Long createWorkOrderFromSaleOrder(Long saleOrderId) {
        // 根据销售订单，为每个自产产品创建工单
        ErpSaleOrderDO saleOrder = saleOrderService.getSaleOrder(saleOrderId);
        if (saleOrder == null) {
            throw exception(SALE_ORDER_NOT_EXISTS);
        }
        List<ErpSaleOrderItemDO> orderItems = saleOrderService.getSaleOrderItemListByOrderId(saleOrderId);
        Long firstWorkOrderId = null;
        for (ErpSaleOrderItemDO orderItem : orderItems) {
            ErpProductDO product = productService.getProduct(orderItem.getProductId());
            // 仅为有 BOM 的自产产品创建工单
            if (product != null && product.getBomId() != null) {
                Long workOrderId = createWorkOrderFromSaleOrder(saleOrderId, orderItem.getProductId(), orderItem.getCount());
                if (firstWorkOrderId == null) {
                    firstWorkOrderId = workOrderId;
                }
            }
        }
        return firstWorkOrderId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createWorkOrderFromSaleOrder(Long saleOrderId, Long productId, BigDecimal quantity) {
        ErpProductDO product = productService.getProduct(productId);
        if (product.getBomId() == null) {
            throw exception(WORK_ORDER_NO_BOM, product.getName());
        }

        ErpWorkOrderDO workOrder = ErpWorkOrderDO.builder()
                .productId(productId)
                .bomId(product.getBomId())
                .planQuantity(quantity)
                .completedQuantity(BigDecimal.ZERO)
                .warehouseId(null)
                .planStartDate(LocalDate.now())
                .planEndDate(LocalDate.now().plusDays(7))
                .status(0)
                .sourceType(1)
                .sourceId(saleOrderId)
                .remark("销售订单自动生成")
                .build();
        return createWorkOrder(workOrder);
    }

    @Override
    public String generateWorkOrderNo() {
        return noRedisDAO.generate("WO");
    }

    @Override
    public List<ErpWorkOrderItemDO> getWorkOrderItems(Long workOrderId) {
        return workOrderItemMapper.selectListByWorkOrderId(workOrderId);
    }

    @Override
    public PageResult<ErpWorkOrderDO> getWorkOrderPage(ErpWorkOrderPageReqVO pageReqVO) {
        return workOrderMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeWorkOrder(Long id) {
        ErpWorkOrderDO workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw exception(WORK_ORDER_NOT_EXISTS);
        }
        if (!workOrder.getStatus().equals(STATUS_IN_PROGRESS)) {
            throw exception(WORK_ORDER_STATUS_INVALID);
        }
        // 1. 回写完工数量 = 计划数量，状态→已完工
        ErpWorkOrderDO updateObj = new ErpWorkOrderDO();
        updateObj.setId(id);
        updateObj.setStatus(STATUS_COMPLETED);
        updateObj.setCompletedQuantity(workOrder.getPlanQuantity());
        workOrderMapper.updateById(updateObj);

        // 2. 成品入库：通过库存记录增加成品库存
        Long warehouseId = workOrder.getWarehouseId();
        if (warehouseId != null) {
            stockRecordService.createStockRecord(new ErpStockRecordCreateReqBO(
                    workOrder.getProductId(), warehouseId, workOrder.getPlanQuantity(),
                    ErpStockRecordBizTypeEnum.PRODUCTION_IN.getType(),
                    workOrder.getId(), workOrder.getId(), workOrder.getWorkOrderNo()));
        }
    }

}
