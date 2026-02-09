package cn.iocoder.yudao.module.crm.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.inbound.CrmChannelInboundPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmChannelInboundDO;

import java.util.Collection;
import java.util.List;

/**
 * CRM 渠道入库 Service 接口
 *
 * @author qoder
 */
public interface CrmChannelInboundService {

    /**
     * 获得渠道入库记录
     *
     * @param id 编号
     * @return 渠道入库记录
     */
    CrmChannelInboundDO getChannelInbound(Long id);

    /**
     * 获得渠道入库记录列表
     *
     * @param ids 编号
     * @return 渠道入库记录列表
     */
    List<CrmChannelInboundDO> getChannelInboundList(Collection<Long> ids);

    /**
     * 获得渠道入库记录分页
     *
     * @param pageReqVO 分页查询
     * @return 渠道入库记录分页
     */
    PageResult<CrmChannelInboundDO> getChannelInboundPage(CrmChannelInboundPageReqVO pageReqVO);

    /**
     * 根据渠道ID获取入库记录列表
     *
     * @param channelId 渠道ID
     * @return 入库记录列表
     */
    List<CrmChannelInboundDO> getChannelInboundListByChannelId(Long channelId);

}
