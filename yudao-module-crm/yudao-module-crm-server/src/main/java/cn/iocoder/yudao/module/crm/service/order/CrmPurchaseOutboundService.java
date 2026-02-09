package cn.iocoder.yudao.module.crm.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.outbound.CrmPurchaseOutboundPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmPurchaseOutboundDO;

import java.util.Collection;
import java.util.List;

/**
 * CRM 采购出库 Service 接口
 *
 * @author qoder
 */
public interface CrmPurchaseOutboundService {

    /**
     * 获得采购出库记录
     *
     * @param id 编号
     * @return 采购出库记录
     */
    CrmPurchaseOutboundDO getPurchaseOutbound(Long id);

    /**
     * 获得采购出库记录列表
     *
     * @param ids 编号
     * @return 采购出库记录列表
     */
    List<CrmPurchaseOutboundDO> getPurchaseOutboundList(Collection<Long> ids);

    /**
     * 获得采购出库记录分页
     *
     * @param pageReqVO 分页查询
     * @return 采购出库记录分页
     */
    PageResult<CrmPurchaseOutboundDO> getPurchaseOutboundPage(CrmPurchaseOutboundPageReqVO pageReqVO);

    /**
     * 根据订单ID获取出库记录列表
     *
     * @param orderId 订单ID
     * @return 出库记录列表
     */
    List<CrmPurchaseOutboundDO> getPurchaseOutboundListByOrderId(Long orderId);

}
