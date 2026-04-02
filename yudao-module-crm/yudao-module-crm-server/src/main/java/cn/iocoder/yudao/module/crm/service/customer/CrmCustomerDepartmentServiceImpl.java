package cn.iocoder.yudao.module.crm.service.customer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.department.CrmCustomerDepartmentPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.department.CrmCustomerDepartmentSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDepartmentDO;
import cn.iocoder.yudao.module.crm.dal.mysql.customer.CrmCustomerDepartmentMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.CUSTOMER_DEPARTMENT_NOT_EXISTS;

/**
 * CRM 客户科室 Service 实现类
 *
 * @author yudao
 */
@Service
@Validated
public class CrmCustomerDepartmentServiceImpl implements CrmCustomerDepartmentService {

    @Resource
    private CrmCustomerDepartmentMapper customerDepartmentMapper;

    @Override
    public Long createCustomerDepartment(CrmCustomerDepartmentSaveReqVO createReqVO) {
        CrmCustomerDepartmentDO department = BeanUtils.toBean(createReqVO, CrmCustomerDepartmentDO.class);
        customerDepartmentMapper.insert(department);
        return department.getId();
    }

    @Override
    public void updateCustomerDepartment(CrmCustomerDepartmentSaveReqVO updateReqVO) {
        validateCustomerDepartmentExists(updateReqVO.getId());
        CrmCustomerDepartmentDO updateObj = BeanUtils.toBean(updateReqVO, CrmCustomerDepartmentDO.class);
        customerDepartmentMapper.updateById(updateObj);
    }

    @Override
    public void deleteCustomerDepartment(Long id) {
        validateCustomerDepartmentExists(id);
        customerDepartmentMapper.deleteById(id);
    }

    @Override
    public CrmCustomerDepartmentDO getCustomerDepartment(Long id) {
        return customerDepartmentMapper.selectById(id);
    }

    @Override
    public PageResult<CrmCustomerDepartmentDO> getCustomerDepartmentPage(CrmCustomerDepartmentPageReqVO pageReqVO) {
        return customerDepartmentMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CrmCustomerDepartmentDO> getCustomerDepartmentListByCustomerId(Long customerId) {
        return customerDepartmentMapper.selectListByCustomerId(customerId);
    }

    private CrmCustomerDepartmentDO validateCustomerDepartmentExists(Long id) {
        CrmCustomerDepartmentDO department = customerDepartmentMapper.selectById(id);
        if (department == null) {
            throw exception(CUSTOMER_DEPARTMENT_NOT_EXISTS);
        }
        return department;
    }

}
