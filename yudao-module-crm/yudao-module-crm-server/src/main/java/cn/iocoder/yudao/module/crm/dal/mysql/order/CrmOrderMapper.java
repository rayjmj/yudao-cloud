package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.order.CrmOrderPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 订单 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmOrderMapper extends BaseMapperX<CrmOrderDO> {

    default CrmOrderDO selectByNo(String no) {
        return selectOne(CrmOrderDO::getNo, no);
    }

    default PageResult<CrmOrderDO> selectPage(CrmOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmOrderDO>()
                .likeIfPresent(CrmOrderDO::getNo, reqVO.getNo())
                .eqIfPresent(CrmOrderDO::getType, reqVO.getType())
                .eqIfPresent(CrmOrderDO::getCustomerId, reqVO.getCustomerId())
                .likeIfPresent(CrmOrderDO::getCustomerName, reqVO.getCustomerName())
                .eqIfPresent(CrmOrderDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(CrmOrderDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(CrmOrderDO::getOrderDate, reqVO.getOrderDate())
                .betweenIfPresent(CrmOrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CrmOrderDO::getId));
    }

    default List<CrmOrderDO> selectListByCustomerId(Long customerId) {
        return selectList(CrmOrderDO::getCustomerId, customerId);
    }

    default Long selectCountByCustomerId(Long customerId) {
        return selectCount(CrmOrderDO::getCustomerId, customerId);
    }

    default Long selectCountByOwnerUserId(Long ownerUserId) {
        return selectCount(CrmOrderDO::getOwnerUserId, ownerUserId);
    }

}
