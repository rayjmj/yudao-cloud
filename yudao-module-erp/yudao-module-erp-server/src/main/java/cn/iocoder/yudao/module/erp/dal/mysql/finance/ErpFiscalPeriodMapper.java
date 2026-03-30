package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalPeriodDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ErpFiscalPeriodMapper extends BaseMapperX<ErpFiscalPeriodDO> {

    default List<ErpFiscalPeriodDO> selectListByFiscalYearId(Long fiscalYearId) {
        return selectList(new LambdaQueryWrapperX<ErpFiscalPeriodDO>()
                .eq(ErpFiscalPeriodDO::getFiscalYearId, fiscalYearId)
                .orderByAsc(ErpFiscalPeriodDO::getPeriodNo));
    }

    default ErpFiscalPeriodDO selectByDate(LocalDate date) {
        return selectOne(new LambdaQueryWrapperX<ErpFiscalPeriodDO>()
                .le(ErpFiscalPeriodDO::getStartDate, date)
                .ge(ErpFiscalPeriodDO::getEndDate, date));
    }

}
