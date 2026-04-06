package cn.iocoder.yudao.module.erp.service.production;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.picking.ErpMaterialPickingPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpMaterialPickingDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpMaterialPickingItemDO;

import java.util.List;

public interface ErpMaterialPickingService {

    Long createPicking(ErpMaterialPickingDO picking, List<ErpMaterialPickingItemDO> items);

    void updatePickingStatus(Long id, Integer status);

    ErpMaterialPickingDO getPicking(Long id);

    List<ErpMaterialPickingItemDO> getPickingItems(Long pickingId);

    String generatePickingNo();

    PageResult<ErpMaterialPickingDO> getPickingPage(ErpMaterialPickingPageReqVO pageReqVO);

    /**
     * 校验领料数量不超过需求量的 110%
     *
     * @param workOrderId 工单编号
     * @param items 领料明细
     */
    void validatePickingQuantity(Long workOrderId, List<ErpMaterialPickingItemDO> items);

    /**
     * 获取指定工单下指定状态的领料单列表
     *
     * @param workOrderId 工单编号
     * @param status      领料单状态
     * @return 领料单列表
     */
    List<ErpMaterialPickingDO> getPickingListByWorkOrderIdAndStatus(Long workOrderId, Integer status);
}
