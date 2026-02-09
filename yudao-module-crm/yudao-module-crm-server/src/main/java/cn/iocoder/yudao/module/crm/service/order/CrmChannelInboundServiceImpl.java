package cn.iocoder.yudao.module.crm.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.inbound.CrmChannelInboundPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmChannelInboundDO;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmChannelInboundMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.List;

/**
 * CRM 渠道入库 Service 实现类
 *
 * @author qoder
 */
@Service
@Validated
@Slf4j
public class CrmChannelInboundServiceImpl implements CrmChannelInboundService {

    @Resource
    private CrmChannelInboundMapper channelInboundMapper;

    @Override
    public CrmChannelInboundDO getChannelInbound(Long id) {
        return channelInboundMapper.selectById(id);
    }

    @Override
    public List<CrmChannelInboundDO> getChannelInboundList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return channelInboundMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<CrmChannelInboundDO> getChannelInboundPage(CrmChannelInboundPageReqVO pageReqVO) {
        return channelInboundMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CrmChannelInboundDO> getChannelInboundListByChannelId(Long channelId) {
        return channelInboundMapper.selectListByChannelId(channelId);
    }

}
