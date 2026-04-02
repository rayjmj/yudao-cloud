package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBudgetItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpBudgetItemMapper extends BaseMapperX<ErpBudgetItemDO> {

    default List<ErpBudgetItemDO> selectListByBudgetId(Long budgetId) {
        return selectList(new LambdaQueryWrapperX<ErpBudgetItemDO>()
                .eq(ErpBudgetItemDO::getBudgetId, budgetId));
    }

    default void deleteByBudgetId(Long budgetId) {
        delete(new LambdaQueryWrapperX<ErpBudgetItemDO>()
                .eq(ErpBudgetItemDO::getBudgetId, budgetId));
    }

    default ErpBudgetItemDO selectByAccountAndPeriod(Long budgetId, Long accountId, Long fiscalPeriodId) {
        return selectOne(new LambdaQueryWrapperX<ErpBudgetItemDO>()
                .eq(ErpBudgetItemDO::getBudgetId, budgetId)
                .eq(ErpBudgetItemDO::getAccountId, accountId)
                .eqIfPresent(ErpBudgetItemDO::getFiscalPeriodId, fiscalPeriodId));
    }

    /**
     * 跨预算查找：按科目+期间汇总预算额度（仅统计已审核预算的明细）
     */
    default List<ErpBudgetItemDO> selectListByAccountAndPeriod(Long accountId, Long fiscalPeriodId) {
        return selectList(new LambdaQueryWrapperX<ErpBudgetItemDO>()
                .eq(ErpBudgetItemDO::getAccountId, accountId)
                .eqIfPresent(ErpBudgetItemDO::getFiscalPeriodId, fiscalPeriodId));
    }

}
