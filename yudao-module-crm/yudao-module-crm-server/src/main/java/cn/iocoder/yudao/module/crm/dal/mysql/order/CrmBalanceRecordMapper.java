package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.balance.CrmBalanceRecordPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmBalanceRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 余额流水 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmBalanceRecordMapper extends BaseMapperX<CrmBalanceRecordDO> {

    default PageResult<CrmBalanceRecordDO> selectPage(CrmBalanceRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmBalanceRecordDO>()
                .eqIfPresent(CrmBalanceRecordDO::getCustomerId, reqVO.getCustomerId())
                .likeIfPresent(CrmBalanceRecordDO::getCustomerName, reqVO.getCustomerName())
                .likeIfPresent(CrmBalanceRecordDO::getSourceNo, reqVO.getSourceNo())
                .eqIfPresent(CrmBalanceRecordDO::getRecordType, reqVO.getRecordType())
                .betweenIfPresent(CrmBalanceRecordDO::getFlowTime, reqVO.getFlowTime())
                .betweenIfPresent(CrmBalanceRecordDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CrmBalanceRecordDO::getId));
    }

    default List<CrmBalanceRecordDO> selectListByCustomerId(Long customerId) {
        return selectList(CrmBalanceRecordDO::getCustomerId, customerId);
    }

}
