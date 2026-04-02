package cn.iocoder.yudao.module.erp.service.production;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.workorder.ErpWorkOrderPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpWorkOrderDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpWorkOrderItemDO;

import java.util.List;

public interface ErpWorkOrderService {

    Long createWorkOrder(ErpWorkOrderDO workOrder);

    void updateWorkOrderStatus(Long id, Integer status);

    ErpWorkOrderDO getWorkOrder(Long id);

    List<ErpWorkOrderItemDO> getWorkOrderItems(Long workOrderId);

    Long createWorkOrderFromSaleOrder(Long saleOrderId);

    Long createWorkOrderFromSaleOrder(Long saleOrderId, Long productId, java.math.BigDecimal quantity);

    String generateWorkOrderNo();

    PageResult<ErpWorkOrderDO> getWorkOrderPage(ErpWorkOrderPageReqVO pageReqVO);

}
