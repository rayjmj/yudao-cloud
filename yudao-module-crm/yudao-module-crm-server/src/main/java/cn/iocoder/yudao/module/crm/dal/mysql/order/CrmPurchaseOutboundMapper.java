package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.outbound.CrmPurchaseOutboundPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmPurchaseOutboundDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 采购出库 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmPurchaseOutboundMapper extends BaseMapperX<CrmPurchaseOutboundDO> {

    default CrmPurchaseOutboundDO selectByOutboundNo(String outboundNo) {
        return selectOne(CrmPurchaseOutboundDO::getOutboundNo, outboundNo);
    }

    default PageResult<CrmPurchaseOutboundDO> selectPage(CrmPurchaseOutboundPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmPurchaseOutboundDO>()
                .likeIfPresent(CrmPurchaseOutboundDO::getOutboundNo, reqVO.getOutboundNo())
                .likeIfPresent(CrmPurchaseOutboundDO::getOrderNo, reqVO.getOrderNo())
                .eqIfPresent(CrmPurchaseOutboundDO::getChannelId, reqVO.getChannelId())
                .likeIfPresent(CrmPurchaseOutboundDO::getChannelName, reqVO.getChannelName())
                .eqIfPresent(CrmPurchaseOutboundDO::getOutboundType, reqVO.getOutboundType())
                .eqIfPresent(CrmPurchaseOutboundDO::getStatus, reqVO.getStatus())
                .likeIfPresent(CrmPurchaseOutboundDO::getProductName, reqVO.getProductName())
                .betweenIfPresent(CrmPurchaseOutboundDO::getOutboundDate, reqVO.getOutboundDate())
                .betweenIfPresent(CrmPurchaseOutboundDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CrmPurchaseOutboundDO::getId));
    }

    default List<CrmPurchaseOutboundDO> selectListByOrderId(Long orderId) {
        return selectList(CrmPurchaseOutboundDO::getOrderId, orderId);
    }

}
