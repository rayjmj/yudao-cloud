package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBudgetDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBudgetItemDO;

import java.util.List;

/**
 * ERP 预算 Service 接口
 */
public interface ErpBudgetService {

    Long createBudget(ErpBudgetDO budget, List<ErpBudgetItemDO> items);

    void updateBudget(ErpBudgetDO budget, List<ErpBudgetItemDO> items);

    void deleteBudget(Long id);

    ErpBudgetDO getBudget(Long id);

    List<ErpBudgetItemDO> getBudgetItemList(Long budgetId);

    /**
     * 获得预算分页
     */
    PageResult<ErpBudgetDO> getBudgetPage(PageParam pageParam, Long fiscalYearId, Integer status);

    /**
     * 更新预算审核状态
     */
    void updateBudgetStatus(Long id, Integer status);

}
