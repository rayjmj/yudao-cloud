package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrTaxCumulativeDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrTaxCumulativeMapper extends BaseMapperX<HrTaxCumulativeDO> {
    default HrTaxCumulativeDO selectByEmployeeIdAndYear(Long employeeId, Integer taxYear) {
        return selectOne(new LambdaQueryWrapperX<HrTaxCumulativeDO>()
                .eq(HrTaxCumulativeDO::getEmployeeId, employeeId)
                .eq(HrTaxCumulativeDO::getTaxYear, taxYear));
    }
}
