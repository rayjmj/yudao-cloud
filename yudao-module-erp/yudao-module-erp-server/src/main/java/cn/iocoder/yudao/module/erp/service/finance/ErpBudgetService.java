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

    /**
     * 预算控制检查（7个检查点统一入口）
     *
     * 检查点：1-费用报销 2-付款申请 3-采购订单 4-学术活动 5-资产采购 6-招聘 7-培训
     *
     * @param bizType 业务类型（检查点编号）
     * @param accountId 会计科目ID
     * @param amount 申请金额
     * @param fiscalPeriodId 会计期间ID
     * @return true=预算充足 false=预算不足
     */
    boolean checkBudget(Integer bizType, Long accountId, java.math.BigDecimal amount, Long fiscalPeriodId);

    /**
     * 预算控制检查（阻断式）——预算不足时直接抛出异常阻止业务审核
     *
     * @param bizType 业务类型
     * @param accountId 会计科目ID
     * @param amount 申请金额
     * @param fiscalPeriodId 会计期间ID（可为null，自动取当前期间）
     */
    void requireBudget(Integer bizType, Long accountId, java.math.BigDecimal amount, Long fiscalPeriodId);

    /**
     * 获取预算使用情况
     */
    java.math.BigDecimal getBudgetUsed(Long accountId, Long fiscalPeriodId);

    /**
     * 获取预算余额
     */
    java.math.BigDecimal getBudgetRemaining(Long accountId, Long fiscalPeriodId);

    /**
     * 获取当前会计期间ID
     */
    Long getCurrentFiscalPeriodId();

}
