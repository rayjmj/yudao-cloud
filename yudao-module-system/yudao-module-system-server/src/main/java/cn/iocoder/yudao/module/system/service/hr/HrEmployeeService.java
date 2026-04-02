package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrEmployeeSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeDO;

public interface HrEmployeeService {

    Long createEmployee(HrEmployeeSaveReqVO createReqVO);

    void updateEmployee(HrEmployeeSaveReqVO updateReqVO);

    void deleteEmployee(Long id);

    HrEmployeeDO getEmployee(Long id);

    HrEmployeeDO getEmployeeByUserId(Long userId);

    PageResult<HrEmployeeDO> getEmployeePage(PageParam pageParam, String name, String employeeNo, Integer employeeType, Integer status);

}
