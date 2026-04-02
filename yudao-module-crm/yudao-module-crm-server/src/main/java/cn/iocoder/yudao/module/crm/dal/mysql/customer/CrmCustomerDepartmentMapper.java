package cn.iocoder.yudao.module.crm.dal.mysql.customer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.department.CrmCustomerDepartmentPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDepartmentDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 客户科室 Mapper
 *
 * @author yudao
 */
@Mapper
public interface CrmCustomerDepartmentMapper extends BaseMapperX<CrmCustomerDepartmentDO> {

    default PageResult<CrmCustomerDepartmentDO> selectPage(CrmCustomerDepartmentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmCustomerDepartmentDO>()
                .eqIfPresent(CrmCustomerDepartmentDO::getCustomerId, reqVO.getCustomerId())
                .likeIfPresent(CrmCustomerDepartmentDO::getName, reqVO.getName())
                .orderByDesc(CrmCustomerDepartmentDO::getId));
    }

    default List<CrmCustomerDepartmentDO> selectListByCustomerId(Long customerId) {
        return selectList(CrmCustomerDepartmentDO::getCustomerId, customerId);
    }

}
