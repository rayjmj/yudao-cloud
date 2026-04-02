package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrEmployeeSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeDO;
import cn.iocoder.yudao.module.system.dal.mysql.hr.HrEmployeeMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.HR_EMPLOYEE_NOT_EXISTS;

@Service
@Validated
public class HrEmployeeServiceImpl implements HrEmployeeService {

    @Resource
    private HrEmployeeMapper employeeMapper;

    @Override
    public Long createEmployee(HrEmployeeSaveReqVO createReqVO) {
        HrEmployeeDO employee = BeanUtils.toBean(createReqVO, HrEmployeeDO.class);
        employeeMapper.insert(employee);
        return employee.getId();
    }

    @Override
    public void updateEmployee(HrEmployeeSaveReqVO updateReqVO) {
        if (employeeMapper.selectById(updateReqVO.getId()) == null) {
            throw exception(HR_EMPLOYEE_NOT_EXISTS);
        }
        HrEmployeeDO updateObj = BeanUtils.toBean(updateReqVO, HrEmployeeDO.class);
        employeeMapper.updateById(updateObj);
    }

    @Override
    public void deleteEmployee(Long id) {
        if (employeeMapper.selectById(id) == null) {
            throw exception(HR_EMPLOYEE_NOT_EXISTS);
        }
        employeeMapper.deleteById(id);
    }

    @Override
    public HrEmployeeDO getEmployee(Long id) {
        return employeeMapper.selectById(id);
    }

    @Override
    public HrEmployeeDO getEmployeeByUserId(Long userId) {
        return employeeMapper.selectByUserId(userId);
    }

    @Override
    public PageResult<HrEmployeeDO> getEmployeePage(PageParam pageParam, String name, String employeeNo, Integer employeeType, Integer status) {
        return employeeMapper.selectPage(pageParam, name, employeeNo, employeeType, status);
    }

}
