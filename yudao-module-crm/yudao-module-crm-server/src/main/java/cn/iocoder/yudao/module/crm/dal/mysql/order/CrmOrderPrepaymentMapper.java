package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.prepayment.CrmOrderPrepaymentPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderPrepaymentDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 预付款管理 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmOrderPrepaymentMapper extends BaseMapperX<CrmOrderPrepaymentDO> {

    default CrmOrderPrepaymentDO selectByPaymentNo(String paymentNo) {
        return selectOne(CrmOrderPrepaymentDO::getPaymentNo, paymentNo);
    }

    default PageResult<CrmOrderPrepaymentDO> selectPage(CrmOrderPrepaymentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmOrderPrepaymentDO>()
                .likeIfPresent(CrmOrderPrepaymentDO::getPaymentNo, reqVO.getPaymentNo())
                .eqIfPresent(CrmOrderPrepaymentDO::getCustomerId, reqVO.getCustomerId())
                .likeIfPresent(CrmOrderPrepaymentDO::getCustomerName, reqVO.getCustomerName())
                .eqIfPresent(CrmOrderPrepaymentDO::getPaymentType, reqVO.getPaymentType())
                .eqIfPresent(CrmOrderPrepaymentDO::getPaymentMethod, reqVO.getPaymentMethod())
                .eqIfPresent(CrmOrderPrepaymentDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(CrmOrderPrepaymentDO::getPaymentDate, reqVO.getPaymentDate())
                .betweenIfPresent(CrmOrderPrepaymentDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CrmOrderPrepaymentDO::getId));
    }

    default List<CrmOrderPrepaymentDO> selectListByCustomerId(Long customerId) {
        return selectList(CrmOrderPrepaymentDO::getCustomerId, customerId);
    }

}
