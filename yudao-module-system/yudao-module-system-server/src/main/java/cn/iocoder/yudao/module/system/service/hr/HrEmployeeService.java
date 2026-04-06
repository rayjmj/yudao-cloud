package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrEmployeeSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeDO;

import java.time.LocalDate;

public interface HrEmployeeService {

    Long createEmployee(HrEmployeeSaveReqVO createReqVO);

    void updateEmployee(HrEmployeeSaveReqVO updateReqVO);

    void deleteEmployee(Long id);

    HrEmployeeDO getEmployee(Long id);

    HrEmployeeDO getEmployeeByUserId(Long userId);

    PageResult<HrEmployeeDO> getEmployeePage(PageParam pageParam, String name, String employeeNo, Integer employeeType, Integer status);

    /**
     * 员工转正
     *
     * @param id 员工编号
     */
    void regularizeEmployee(Long id);

    /**
     * 员工离职
     *
     * @param id 员工编号
     * @param leaveDate 离职日期
     */
    void terminateEmployee(Long id, LocalDate leaveDate);

}
