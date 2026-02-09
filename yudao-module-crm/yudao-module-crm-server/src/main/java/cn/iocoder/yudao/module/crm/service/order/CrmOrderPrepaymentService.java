package cn.iocoder.yudao.module.crm.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.prepayment.CrmOrderPrepaymentPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.prepayment.CrmOrderPrepaymentSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderPrepaymentDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;

/**
 * CRM 预付款管理 Service 接口
 *
 * @author qoder
 */
public interface CrmOrderPrepaymentService {

    /**
     * 创建预付款记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createOrderPrepayment(@Valid CrmOrderPrepaymentSaveReqVO createReqVO);

    /**
     * 更新预付款记录
     *
     * @param updateReqVO 更新信息
     */
    void updateOrderPrepayment(@Valid CrmOrderPrepaymentSaveReqVO updateReqVO);

    /**
     * 删除预付款记录
     *
     * @param id 编号
     */
    void deleteOrderPrepayment(Long id);

    /**
     * 确认预付款
     *
     * @param id     编号
     * @param userId 确认人ID
     */
    void confirmPrepayment(Long id, Long userId);

    /**
     * 获得预付款记录
     *
     * @param id 编号
     * @return 预付款记录
     */
    CrmOrderPrepaymentDO getOrderPrepayment(Long id);

    /**
     * 获得预付款记录列表
     *
     * @param ids 编号
     * @return 预付款记录列表
     */
    List<CrmOrderPrepaymentDO> getOrderPrepaymentList(Collection<Long> ids);

    /**
     * 获得预付款记录分页
     *
     * @param pageReqVO 分页查询
     * @return 预付款记录分页
     */
    PageResult<CrmOrderPrepaymentDO> getOrderPrepaymentPage(CrmOrderPrepaymentPageReqVO pageReqVO);

    /**
     * 根据客户ID获取预付款记录列表
     *
     * @param customerId 客户ID
     * @return 预付款记录列表
     */
    List<CrmOrderPrepaymentDO> getOrderPrepaymentListByCustomerId(Long customerId);

}
