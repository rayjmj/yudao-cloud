package cn.iocoder.yudao.module.crm.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.stock.CrmChannelStockPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmChannelStockDO;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmChannelStockMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.List;

/**
 * CRM 渠道库存 Service 实现类
 *
 * @author qoder
 */
@Service
@Validated
@Slf4j
public class CrmChannelStockServiceImpl implements CrmChannelStockService {

    @Resource
    private CrmChannelStockMapper channelStockMapper;

    @Override
    public CrmChannelStockDO getChannelStock(Long id) {
        return channelStockMapper.selectById(id);
    }

    @Override
    public List<CrmChannelStockDO> getChannelStockList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return channelStockMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<CrmChannelStockDO> getChannelStockPage(CrmChannelStockPageReqVO pageReqVO) {
        return channelStockMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CrmChannelStockDO> getChannelStockListByChannelId(Long channelId) {
        return channelStockMapper.selectListByChannelId(channelId);
    }

}
