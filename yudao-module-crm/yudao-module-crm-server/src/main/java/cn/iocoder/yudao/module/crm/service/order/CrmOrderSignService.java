package cn.iocoder.yudao.module.crm.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.sign.CrmOrderSignPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.sign.CrmOrderSignSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderSignDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;

/**
 * CRM 订单签收 Service 接口
 *
 * @author qoder
 */
public interface CrmOrderSignService {

    /**
     * 创建订单签收记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createOrderSign(@Valid CrmOrderSignSaveReqVO createReqVO);

    /**
     * 更新订单签收记录
     *
     * @param updateReqVO 更新信息
     */
    void updateOrderSign(@Valid CrmOrderSignSaveReqVO updateReqVO);

    /**
     * 删除订单签收记录
     *
     * @param id 编号
     */
    void deleteOrderSign(Long id);

    /**
     * 签收确认
     *
     * @param id           签收记录ID
     * @param signImages   签收图片
     * @param signRemark   签收备注
     * @param userId       签收人ID
     */
    void confirmSign(Long id, String signImages, String signRemark, Long userId);

    /**
     * 拒收
     *
     * @param id         签收记录ID
     * @param signRemark 拒收原因
     * @param userId     操作人ID
     */
    void rejectSign(Long id, String signRemark, Long userId);

    /**
     * 获得订单签收记录
     *
     * @param id 编号
     * @return 订单签收记录
     */
    CrmOrderSignDO getOrderSign(Long id);

    /**
     * 获得订单签收记录列表
     *
     * @param ids 编号
     * @return 订单签收记录列表
     */
    List<CrmOrderSignDO> getOrderSignList(Collection<Long> ids);

    /**
     * 获得订单签收记录分页
     *
     * @param pageReqVO 分页查询
     * @return 订单签收记录分页
     */
    PageResult<CrmOrderSignDO> getOrderSignPage(CrmOrderSignPageReqVO pageReqVO);

    /**
     * 根据订单ID获取签收记录
     *
     * @param orderId 订单ID
     * @return 签收记录
     */
    CrmOrderSignDO getOrderSignByOrderId(Long orderId);

    /**
     * 根据订单ID获取签收记录列表
     *
     * @param orderId 订单ID
     * @return 签收记录列表
     */
    List<CrmOrderSignDO> getOrderSignListByOrderId(Long orderId);

}
