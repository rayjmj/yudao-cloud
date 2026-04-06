package cn.iocoder.yudao.module.bpm.service.oa;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.api.task.BpmProcessInstanceApi;
import cn.iocoder.yudao.module.bpm.api.task.dto.BpmProcessInstanceCreateReqDTO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaExpenseDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaExpenseItemDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.oa.BpmOaExpenseItemMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.oa.BpmOaExpenseMapper;
import cn.iocoder.yudao.module.bpm.dal.redis.no.BpmNoRedisDAO;
import cn.iocoder.yudao.module.bpm.enums.task.BpmTaskStatusEnum;
import cn.iocoder.yudao.module.erp.api.finance.ErpOaFinanceApi;
import cn.iocoder.yudao.module.erp.api.finance.dto.ErpIntegratedJournalCreateReqDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class BpmOaExpenseServiceImpl implements BpmOaExpenseService {

    public static final String PROCESS_KEY = "oa_expense";

    /** 草稿状态 */
    private static final int STATUS_DRAFT = BpmTaskStatusEnum.NOT_START.getStatus();
    /** 驳回状态 */
    private static final int STATUS_REJECT = BpmTaskStatusEnum.REJECT.getStatus();

    @Resource
    private BpmOaExpenseMapper expenseMapper;
    @Resource
    private BpmOaExpenseItemMapper itemMapper;
    @Resource
    private BpmProcessInstanceApi processInstanceApi;
    @Resource
    private ErpOaFinanceApi erpOaFinanceApi;
    @Resource
    private BpmNoRedisDAO noRedisDAO;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createExpense(Long userId, BpmOaExpenseDO expense, List<BpmOaExpenseItemDO> items) {
        // 设置申请人和状态
        expense.setUserId(userId);
        expense.setStatus(STATUS_DRAFT);
        // 计算总金额
        BigDecimal totalAmount = items.stream()
                .map(BpmOaExpenseItemDO::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        expense.setTotalAmount(totalAmount);
        // 生成报销单号（Redis 原子递增，并发安全）
        expense.setExpenseNo(noRedisDAO.generate(BpmNoRedisDAO.EXPENSE_NO_PREFIX));

        expenseMapper.insert(expense);
        if (items != null) {
            items.forEach(item -> {
                item.setExpenseId(expense.getId());
                itemMapper.insert(item);
            });
        }
        return expense.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpense(BpmOaExpenseDO expense, List<BpmOaExpenseItemDO> items) {
        BpmOaExpenseDO existing = expenseMapper.selectById(expense.getId());
        if (existing == null) {
            throw exception(OA_EXPENSE_NOT_EXISTS);
        }
        // 只允许草稿/驳回状态修改
        if (existing.getStatus() != STATUS_DRAFT && existing.getStatus() != STATUS_REJECT) {
            throw exception(OA_EXPENSE_STATUS_NOT_ALLOW);
        }
        // 重新计算总金额
        if (items != null && !items.isEmpty()) {
            BigDecimal totalAmount = items.stream()
                    .map(BpmOaExpenseItemDO::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            expense.setTotalAmount(totalAmount);
        }
        expenseMapper.updateById(expense);
        if (items != null) {
            itemMapper.deleteByExpenseId(expense.getId());
            items.forEach(item -> {
                item.setExpenseId(expense.getId());
                itemMapper.insert(item);
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitExpense(Long id, Long userId) {
        BpmOaExpenseDO expense = expenseMapper.selectById(id);
        if (expense == null) {
            throw exception(OA_EXPENSE_NOT_EXISTS);
        }
        // 幂等：已提交过则跳过
        if (expense.getProcessInstanceId() != null
                && BpmTaskStatusEnum.RUNNING.getStatus().equals(expense.getStatus())) {
            return;
        }
        // 预算校验：有费用科目时校验预算是否充足
        if (expense.getAccountId() != null && expense.getTotalAmount() != null) {
            Boolean budgetOk = erpOaFinanceApi.checkBudget(1, expense.getAccountId(), expense.getTotalAmount()).getCheckedData();
            if (Boolean.FALSE.equals(budgetOk)) {
                throw exception(OA_EXPENSE_BUDGET_EXCEEDED);
            }
        }
        // 发起 BPM 流程
        Map<String, Object> processInstanceVariables = new HashMap<>();
        processInstanceVariables.put("totalAmount", expense.getTotalAmount());
        String processInstanceId = processInstanceApi.createProcessInstance(userId,
                new BpmProcessInstanceCreateReqDTO()
                        .setProcessDefinitionKey(PROCESS_KEY)
                        .setVariables(processInstanceVariables)
                        .setBusinessKey(String.valueOf(expense.getId()))
        ).getCheckedData();
        // 更新状态为审批中，并记录流程实例ID
        expenseMapper.updateById(new BpmOaExpenseDO()
                .setId(id)
                .setProcessInstanceId(processInstanceId)
                .setStatus(BpmTaskStatusEnum.RUNNING.getStatus()));
    }

    @Override
    public void updateExpenseStatus(Long id, Integer status) {
        BpmOaExpenseDO expense = expenseMapper.selectById(id);
        if (expense == null) {
            throw exception(OA_EXPENSE_NOT_EXISTS);
        }
        expenseMapper.updateById(new BpmOaExpenseDO().setId(id).setStatus(status));
        if (BpmTaskStatusEnum.APPROVE.getStatus().equals(status)
                && expense.getJournalEntryId() == null
                && expense.getTotalAmount() != null
                && expense.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
            postExpenseJournalIfPossible(expense);
        }
    }

    /**
     * 报销审批通过后生成 ERP 记账凭证（需表头已维护费用科目 accountId）
     */
    private void postExpenseJournalIfPossible(BpmOaExpenseDO expense) {
        if (expense.getAccountId() == null) {
            log.warn("[postExpenseJournalIfPossible][expenseId({}) 未设置费用科目 accountId，跳过 ERP 凭证]", expense.getId());
            return;
        }
        try {
            LocalDate postingDate = LocalDate.now();
            List<BpmOaExpenseItemDO> items = itemMapper.selectListByExpenseId(expense.getId());
            if (CollUtil.isNotEmpty(items) && items.get(0).getExpenseDate() != null) {
                postingDate = items.get(0).getExpenseDate();
            }
            ErpIntegratedJournalCreateReqDTO dto = new ErpIntegratedJournalCreateReqDTO();
            dto.setSourceType("OA_EXPENSE");
            dto.setSourceId(expense.getId());
            dto.setPostingDate(postingDate);
            dto.setDebitAccountId(expense.getAccountId());
            dto.setAmount(expense.getTotalAmount());
            dto.setCostCenterId(expense.getCostCenterId());
            dto.setRemark("报销-" + expense.getExpenseNo());
            Long journalId = erpOaFinanceApi.createIntegratedJournal(dto).getCheckedData();
            expenseMapper.updateById(new BpmOaExpenseDO().setId(expense.getId()).setJournalEntryId(journalId));
        } catch (Exception e) {
            log.error("[postExpenseJournalIfPossible][expenseId({}) 生成 ERP 凭证失败]", expense.getId(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExpense(Long id) {
        BpmOaExpenseDO expense = expenseMapper.selectById(id);
        if (expense == null) {
            throw exception(OA_EXPENSE_NOT_EXISTS);
        }
        // 只允许草稿状态删除
        if (expense.getStatus() != STATUS_DRAFT) {
            throw exception(OA_EXPENSE_STATUS_NOT_ALLOW);
        }
        expenseMapper.deleteById(id);
        itemMapper.deleteByExpenseId(id);
    }

    @Override
    public BpmOaExpenseDO getExpense(Long id) {
        return expenseMapper.selectById(id);
    }

    @Override
    public PageResult<BpmOaExpenseDO> getExpensePage(Integer pageNo, Integer pageSize, Long userId, Integer status) {
        return expenseMapper.selectPage(pageNo, pageSize, userId, status);
    }

    @Override
    public List<BpmOaExpenseItemDO> getExpenseItemList(Long expenseId) {
        return itemMapper.selectListByExpenseId(expenseId);
    }
}
