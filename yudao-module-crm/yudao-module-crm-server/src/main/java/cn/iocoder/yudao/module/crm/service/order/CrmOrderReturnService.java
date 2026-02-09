package cn.iocoder.yudao.module.crm.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.returns.CrmOrderReturnPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.returns.CrmOrderReturnSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderReturnDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderReturnProductDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;

/**
 * CRM 退货管理 Service 接口
 *
 * @author qoder
 */
public interface CrmOrderReturnService {

    /**
     * 创建退货单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createOrderReturn(@Valid CrmOrderReturnSaveReqVO createReqVO);

    /**
     * 更新退货单
     *
     * @param updateReqVO 更新信息
     */
    void updateOrderReturn(@Valid CrmOrderReturnSaveReqVO updateReqVO);

    /**
     * 删除退货单
     *
     * @param id 编号
     */
    void deleteOrderReturn(Long id);

    /**
     * 提交退货申请
     *
     * @param id 编号
     */
    void submitOrderReturn(Long id);

    /**
     * 审核退货单
     *
     * @param id       编号
     * @param status   审核状态
     * @param remark   审核备注
     * @param userId   审核人ID
     */
    void auditOrderReturn(Long id, Integer status, String remark, Long userId);

    /**
     * 获得退货单
     *
     * @param id 编号
     * @return 退货单
     */
    CrmOrderReturnDO getOrderReturn(Long id);

    /**
     * 获得退货单列表
     *
     * @param ids 编号
     * @return 退货单列表
     */
    List<CrmOrderReturnDO> getOrderReturnList(Collection<Long> ids);

    /**
     * 获得退货单分页
     *
     * @param pageReqVO 分页查询
     * @return 退货单分页
     */
    PageResult<CrmOrderReturnDO> getOrderReturnPage(CrmOrderReturnPageReqVO pageReqVO);

    /**
     * 根据退货单ID获取退货产品列表
     *
     * @param returnId 退货单ID
     * @return 退货产品列表
     */
    List<CrmOrderReturnProductDO> getOrderReturnProductListByReturnId(Long returnId);

}
