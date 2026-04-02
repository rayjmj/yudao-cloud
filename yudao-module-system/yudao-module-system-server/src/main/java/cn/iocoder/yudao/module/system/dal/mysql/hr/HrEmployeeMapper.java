package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrEmployeeMapper extends BaseMapperX<HrEmployeeDO> {

    default PageResult<HrEmployeeDO> selectPage(PageParam reqVO, String name, String employeeNo, Integer employeeType, Integer status) {
        return selectPage(reqVO, new LambdaQueryWrapperX<HrEmployeeDO>()
                .likeIfPresent(HrEmployeeDO::getName, name)
                .likeIfPresent(HrEmployeeDO::getEmployeeNo, employeeNo)
                .eqIfPresent(HrEmployeeDO::getEmployeeType, employeeType)
                .eqIfPresent(HrEmployeeDO::getStatus, status)
                .orderByDesc(HrEmployeeDO::getId));
    }

    default HrEmployeeDO selectByUserId(Long userId) {
        return selectOne(HrEmployeeDO::getUserId, userId);
    }

}
