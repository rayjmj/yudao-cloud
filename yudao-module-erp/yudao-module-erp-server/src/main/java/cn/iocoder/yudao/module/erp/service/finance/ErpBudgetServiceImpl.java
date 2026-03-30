package cn.iocoder.yudao.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBudgetDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBudgetItemDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpBudgetItemMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpBudgetMapper;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
public class ErpBudgetServiceImpl implements ErpBudgetService {

    @Resource
    private ErpBudgetMapper budgetMapper;
    @Resource
    private ErpBudgetItemMapper budgetItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBudget(ErpBudgetDO budget, List<ErpBudgetItemDO> items) {
        budget.setStatus(ErpAuditStatus.PROCESS.getStatus());
        budgetMapper.insert(budget);
        if (CollUtil.isNotEmpty(items)) {
            for (ErpBudgetItemDO item : items) {
                item.setBudgetId(budget.getId());
            }
            budgetItemMapper.insertBatch(items);
        }
        return budget.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBudget(ErpBudgetDO budget, List<ErpBudgetItemDO> items) {
        ErpBudgetDO existing = validateBudgetExists(budget.getId());
        if (ErpAuditStatus.APPROVE.getStatus().equals(existing.getStatus())) {
            throw exception(BUDGET_DELETE_FAIL_APPROVE, existing.getName());
        }
        budgetMapper.updateById(budget);
        // 重建明细
        budgetItemMapper.deleteByBudgetId(budget.getId());
        if (CollUtil.isNotEmpty(items)) {
            for (ErpBudgetItemDO item : items) {
                item.setId(null);
                item.setBudgetId(budget.getId());
            }
            budgetItemMapper.insertBatch(items);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBudget(Long id) {
        ErpBudgetDO existing = validateBudgetExists(id);
        if (ErpAuditStatus.APPROVE.getStatus().equals(existing.getStatus())) {
            throw exception(BUDGET_DELETE_FAIL_APPROVE, existing.getName());
        }
        budgetItemMapper.deleteByBudgetId(id);
        budgetMapper.deleteById(id);
    }

    @Override
    public ErpBudgetDO getBudget(Long id) {
        return budgetMapper.selectById(id);
    }

    @Override
    public List<ErpBudgetItemDO> getBudgetItemList(Long budgetId) {
        return budgetItemMapper.selectListByBudgetId(budgetId);
    }

    @Override
    public PageResult<ErpBudgetDO> getBudgetPage(PageParam pageParam, Long fiscalYearId, Integer status) {
        return budgetMapper.selectPage(pageParam, fiscalYearId, status);
    }

    @Override
    public void updateBudgetStatus(Long id, Integer status) {
        validateBudgetExists(id);
        budgetMapper.updateById(ErpBudgetDO.builder().id(id).status(status).build());
    }

    private ErpBudgetDO validateBudgetExists(Long id) {
        ErpBudgetDO budget = budgetMapper.selectById(id);
        if (budget == null) {
            throw exception(BUDGET_NOT_EXISTS);
        }
        return budget;
    }

}
