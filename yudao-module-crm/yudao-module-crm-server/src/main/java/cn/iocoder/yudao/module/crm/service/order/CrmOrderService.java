package cn.iocoder.yudao.module.crm.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.order.CrmOrderPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.order.CrmOrderSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderProductDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;

/**
 * CRM 订单 Service 接口
 *
 * @author qoder
 */
public interface CrmOrderService {

    /**
     * 创建订单
     *
     * @param createReqVO 创建信息
     * @param userId      用户编号
     * @return 编号
     */
    Long createOrder(@Valid CrmOrderSaveReqVO createReqVO, Long userId);

    /**
     * 更新订单
     *
     * @param updateReqVO 更新信息
     */
    void updateOrder(@Valid CrmOrderSaveReqVO updateReqVO);

    /**
     * 删除订单
     *
     * @param id 编号
     */
    void deleteOrder(Long id);

    /**
     * 提交订单
     *
     * @param id     订单编号
     * @param userId 用户编号
     */
    void submitOrder(Long id, Long userId);

    /**
     * 审核订单
     *
     * @param id     订单编号
     * @param status 审核状态
     * @param userId 用户编号
     */
    void auditOrder(Long id, Integer status, Long userId);

    /**
     * 取消订单
     *
     * @param id 编号
     */
    void cancelOrder(Long id);

    /**
     * 获得订单
     *
     * @param id 编号
     * @return 订单
     */
    CrmOrderDO getOrder(Long id);

    /**
     * 校验订单是否合法
     *
     * @param id 编号
     * @return 订单
     */
    CrmOrderDO validateOrder(Long id);

    /**
     * 获得订单列表
     *
     * @param ids 编号
     * @return 订单列表
     */
    List<CrmOrderDO> getOrderList(Collection<Long> ids);

    /**
     * 获得订单 Map
     *
     * @param ids 编号
     * @return 订单 Map
     */
    default Map<Long, CrmOrderDO> getOrderMap(Collection<Long> ids) {
        return convertMap(getOrderList(ids), CrmOrderDO::getId);
    }

    /**
     * 获得订单分页
     *
     * @param pageReqVO 分页查询
     * @return 订单分页
     */
    PageResult<CrmOrderDO> getOrderPage(CrmOrderPageReqVO pageReqVO);

    /**
     * 获取关联客户的订单数量
     *
     * @param customerId 客户编号
     * @return 数量
     */
    Long getOrderCountByCustomerId(Long customerId);

    /**
     * 根据订单编号，获得订单的产品列表
     *
     * @param orderId 订单编号
     * @return 产品列表
     */
    List<CrmOrderProductDO> getOrderProductListByOrderId(Long orderId);

    /**
     * 获得订单列表
     *
     * @param customerId 客户编号
     * @return 订单列表
     */
    List<CrmOrderDO> getOrderListByCustomerId(Long customerId);

}
