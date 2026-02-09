package cn.iocoder.yudao.module.crm.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.stock.CrmChannelStockPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmChannelStockDO;

import java.util.Collection;
import java.util.List;

/**
 * CRM 渠道库存 Service 接口
 *
 * @author qoder
 */
public interface CrmChannelStockService {

    /**
     * 获得渠道库存
     *
     * @param id 编号
     * @return 渠道库存
     */
    CrmChannelStockDO getChannelStock(Long id);

    /**
     * 获得渠道库存列表
     *
     * @param ids 编号
     * @return 渠道库存列表
     */
    List<CrmChannelStockDO> getChannelStockList(Collection<Long> ids);

    /**
     * 获得渠道库存分页
     *
     * @param pageReqVO 分页查询
     * @return 渠道库存分页
     */
    PageResult<CrmChannelStockDO> getChannelStockPage(CrmChannelStockPageReqVO pageReqVO);

    /**
     * 根据渠道ID获取库存列表
     *
     * @param channelId 渠道ID
     * @return 库存列表
     */
    List<CrmChannelStockDO> getChannelStockListByChannelId(Long channelId);

}
