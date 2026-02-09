package cn.iocoder.yudao.module.crm.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.outbound.CrmPurchaseOutboundPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmPurchaseOutboundDO;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmPurchaseOutboundMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.List;

/**
 * CRM 采购出库 Service 实现类
 *
 * @author qoder
 */
@Service
@Validated
@Slf4j
public class CrmPurchaseOutboundServiceImpl implements CrmPurchaseOutboundService {

    @Resource
    private CrmPurchaseOutboundMapper purchaseOutboundMapper;

    @Override
    public CrmPurchaseOutboundDO getPurchaseOutbound(Long id) {
        return purchaseOutboundMapper.selectById(id);
    }

    @Override
    public List<CrmPurchaseOutboundDO> getPurchaseOutboundList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return purchaseOutboundMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<CrmPurchaseOutboundDO> getPurchaseOutboundPage(CrmPurchaseOutboundPageReqVO pageReqVO) {
        return purchaseOutboundMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CrmPurchaseOutboundDO> getPurchaseOutboundListByOrderId(Long orderId) {
        return purchaseOutboundMapper.selectListByOrderId(orderId);
    }

}
