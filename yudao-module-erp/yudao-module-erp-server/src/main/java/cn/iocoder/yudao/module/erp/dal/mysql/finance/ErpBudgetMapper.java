package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBudgetDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpBudgetMapper extends BaseMapperX<ErpBudgetDO> {

    default PageResult<ErpBudgetDO> selectPage(PageParam pageParam, Long fiscalYearId, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<ErpBudgetDO>()
                .eqIfPresent(ErpBudgetDO::getFiscalYearId, fiscalYearId)
                .eqIfPresent(ErpBudgetDO::getStatus, status)
                .orderByDesc(ErpBudgetDO::getId));
    }

}
