package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.downstream.CrmOrderDownstreamPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderDownstreamDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 下游订单处理 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmOrderDownstreamMapper extends BaseMapperX<CrmOrderDownstreamDO> {

    default PageResult<CrmOrderDownstreamDO> selectPage(CrmOrderDownstreamPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmOrderDownstreamDO>()
                .likeIfPresent(CrmOrderDownstreamDO::getOrderNo, reqVO.getOrderNo())
                .eqIfPresent(CrmOrderDownstreamDO::getDownstreamStatus, reqVO.getDownstreamStatus())
                .likeIfPresent(CrmOrderDownstreamDO::getDownstreamCustomer, reqVO.getDownstreamCustomer())
                .eqIfPresent(CrmOrderDownstreamDO::getOrderType, reqVO.getOrderType())
                .betweenIfPresent(CrmOrderDownstreamDO::getOrderDate, reqVO.getOrderDate())
                .betweenIfPresent(CrmOrderDownstreamDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CrmOrderDownstreamDO::getId));
    }

    default List<CrmOrderDownstreamDO> selectListByOrderId(Long orderId) {
        return selectList(CrmOrderDownstreamDO::getOrderId, orderId);
    }

}
