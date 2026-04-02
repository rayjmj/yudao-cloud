package cn.iocoder.yudao.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBudgetDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBudgetItemDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalPeriodDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpBudgetItemMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpBudgetMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFiscalPeriodMapper;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class ErpBudgetServiceImpl implements ErpBudgetService {

    @Resource
    private ErpBudgetMapper budgetMapper;
    @Resource
    private ErpBudgetItemMapper budgetItemMapper;
    @Resource
    private ErpGlEntryService glEntryService;
    @Resource
    private ErpFiscalPeriodMapper fiscalPeriodMapper;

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

    // ==================== 预算控制7检查点 ====================

    /**
     * 业务类型名称映射
     */
    private static final String[] BIZ_TYPE_NAMES = {
            "", "费用报销", "付款申请", "采购订单", "学术活动", "资产采购", "招聘", "培训"
    };

    @Override
    public boolean checkBudget(Integer bizType, Long accountId, BigDecimal amount, Long fiscalPeriodId) {
        BigDecimal remaining = getBudgetRemaining(accountId, fiscalPeriodId);
        if (remaining == null) {
            // 无预算限制，放行
            return true;
        }
        if (remaining.compareTo(amount) < 0) {
            String bizName = (bizType != null && bizType > 0 && bizType < BIZ_TYPE_NAMES.length)
                    ? BIZ_TYPE_NAMES[bizType] : "未知业务";
            log.warn("[checkBudget] {}预算不足: 科目={}, 期间={}, 申请={}, 剩余={}",
                    bizName, accountId, fiscalPeriodId, amount, remaining);
            return false;
        }
        return true;
    }

    @Override
    public void requireBudget(Integer bizType, Long accountId, BigDecimal amount, Long fiscalPeriodId) {
        // 自动补全期间
        if (fiscalPeriodId == null) {
            fiscalPeriodId = getCurrentFiscalPeriodId();
        }
        if (fiscalPeriodId == null || accountId == null) {
            // 期间或科目未配置，降级放行
            return;
        }
        BigDecimal remaining = getBudgetRemaining(accountId, fiscalPeriodId);
        if (remaining == null) {
            // 无预算设置，放行
            return;
        }
        if (remaining.compareTo(amount) < 0) {
            throw exception(BUDGET_EXCEEDED, accountId, fiscalPeriodId, amount, remaining);
        }
    }

    @Override
    public BigDecimal getBudgetUsed(Long accountId, Long fiscalPeriodId) {
        // 从GL Entry中统计该科目+期间的实际发生额
        if (glEntryService != null) {
            return glEntryService.getAccountBalance(accountId, fiscalPeriodId);
        }
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getBudgetRemaining(Long accountId, Long fiscalPeriodId) {
        // 1. 跨预算汇总：查找所有包含该科目+期间的预算明细
        List<ErpBudgetItemDO> items = budgetItemMapper.selectListByAccountAndPeriod(accountId, fiscalPeriodId);
        if (CollUtil.isEmpty(items)) {
            return null; // 无预算设置
        }
        // 汇总预算额度（支持多个预算表对同一科目+期间设定额度）
        BigDecimal totalBudget = items.stream()
                .map(ErpBudgetItemDO::getBudgetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 2. 已使用额度
        BigDecimal used = getBudgetUsed(accountId, fiscalPeriodId);
        // 3. 预算余额
        return totalBudget.subtract(used);
    }

    @Override
    public Long getCurrentFiscalPeriodId() {
        ErpFiscalPeriodDO period = fiscalPeriodMapper.selectByDate(LocalDate.now());
        return period != null ? period.getId() : null;
    }

}
