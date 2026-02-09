package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.returns.CrmOrderReturnPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderReturnDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 退货管理 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmOrderReturnMapper extends BaseMapperX<CrmOrderReturnDO> {

    default CrmOrderReturnDO selectByReturnNo(String returnNo) {
        return selectOne(CrmOrderReturnDO::getReturnNo, returnNo);
    }

    default PageResult<CrmOrderReturnDO> selectPage(CrmOrderReturnPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmOrderReturnDO>()
                .likeIfPresent(CrmOrderReturnDO::getReturnNo, reqVO.getReturnNo())
                .likeIfPresent(CrmOrderReturnDO::getOrderNo, reqVO.getOrderNo())
                .eqIfPresent(CrmOrderReturnDO::getCustomerId, reqVO.getCustomerId())
                .likeIfPresent(CrmOrderReturnDO::getCustomerName, reqVO.getCustomerName())
                .eqIfPresent(CrmOrderReturnDO::getReturnType, reqVO.getReturnType())
                .eqIfPresent(CrmOrderReturnDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(CrmOrderReturnDO::getReturnDate, reqVO.getReturnDate())
                .betweenIfPresent(CrmOrderReturnDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CrmOrderReturnDO::getId));
    }

    default List<CrmOrderReturnDO> selectListByOrderId(Long orderId) {
        return selectList(CrmOrderReturnDO::getOrderId, orderId);
    }

    default Long selectCountByCustomerId(Long customerId) {
        return selectCount(CrmOrderReturnDO::getCustomerId, customerId);
    }

}
