package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.sign.CrmOrderSignPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderSignDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 订单签收 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmOrderSignMapper extends BaseMapperX<CrmOrderSignDO> {

    default PageResult<CrmOrderSignDO> selectPage(CrmOrderSignPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmOrderSignDO>()
                .likeIfPresent(CrmOrderSignDO::getOrderNo, reqVO.getOrderNo())
                .likeIfPresent(CrmOrderSignDO::getOutboundNo, reqVO.getOutboundNo())
                .likeIfPresent(CrmOrderSignDO::getLogisticsNo, reqVO.getLogisticsNo())
                .eqIfPresent(CrmOrderSignDO::getSignStatus, reqVO.getSignStatus())
                .betweenIfPresent(CrmOrderSignDO::getSignDate, reqVO.getSignDate())
                .betweenIfPresent(CrmOrderSignDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CrmOrderSignDO::getId));
    }

    default List<CrmOrderSignDO> selectListByOrderId(Long orderId) {
        return selectList(CrmOrderSignDO::getOrderId, orderId);
    }

    default CrmOrderSignDO selectByOrderId(Long orderId) {
        return selectOne(CrmOrderSignDO::getOrderId, orderId);
    }

}
