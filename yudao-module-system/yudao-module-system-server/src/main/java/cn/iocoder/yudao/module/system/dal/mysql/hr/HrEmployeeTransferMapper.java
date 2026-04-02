package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeTransferDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrEmployeeTransferMapper extends BaseMapperX<HrEmployeeTransferDO> {

    default PageResult<HrEmployeeTransferDO> selectPage(PageParam pageParam, Long employeeId, Integer transferType, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<HrEmployeeTransferDO>()
                .eqIfPresent(HrEmployeeTransferDO::getEmployeeId, employeeId)
                .eqIfPresent(HrEmployeeTransferDO::getTransferType, transferType)
                .eqIfPresent(HrEmployeeTransferDO::getStatus, status)
                .orderByDesc(HrEmployeeTransferDO::getId));
    }
}
