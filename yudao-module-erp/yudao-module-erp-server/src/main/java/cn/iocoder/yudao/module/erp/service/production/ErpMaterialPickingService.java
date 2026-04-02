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

}
