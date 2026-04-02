package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeSalaryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HrEmployeeSalaryMapper extends BaseMapperX<HrEmployeeSalaryDO> {
    default PageResult<HrEmployeeSalaryDO> selectPage(Integer pageNo, Integer pageSize, Long employeeId) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<HrEmployeeSalaryDO>()
                .eqIfPresent(HrEmployeeSalaryDO::getEmployeeId, employeeId)
                .orderByDesc(HrEmployeeSalaryDO::getId));
    }
    default HrEmployeeSalaryDO selectByEmployeeId(Long employeeId) {
        return selectOne(HrEmployeeSalaryDO::getEmployeeId, employeeId);
    }

    /**
     * 查询指定部门下所有员工的薪资档案
     * 通过子查询关联 hr_employee 和 system_users 表按部门过滤
     */
    default List<HrEmployeeSalaryDO> selectListByDeptId(Long deptId) {
        return selectList(new LambdaQueryWrapperX<HrEmployeeSalaryDO>()
                .inSql(HrEmployeeSalaryDO::getEmployeeId,
                        "SELECT e.id FROM hr_employee e INNER JOIN system_users u ON e.user_id = u.id WHERE u.dept_id = " + deptId)
                .orderByAsc(HrEmployeeSalaryDO::getEmployeeId));
    }
}
