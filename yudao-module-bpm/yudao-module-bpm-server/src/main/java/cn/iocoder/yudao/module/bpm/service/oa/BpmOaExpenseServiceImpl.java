package cn.iocoder.yudao.module.bpm.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.api.task.BpmProcessInstanceApi;
import cn.iocoder.yudao.module.bpm.api.task.dto.BpmProcessInstanceCreateReqDTO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaExpenseDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaExpenseItemDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.oa.BpmOaExpenseItemMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.oa.BpmOaExpenseMapper;
import cn.iocoder.yudao.module.bpm.enums.task.BpmTaskStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.OA_EXPENSE_NOT_EXISTS;

@Service
@Validated
public class BpmOaExpenseServiceImpl implements BpmOaExpenseService {

    public static final String PROCESS_KEY = "oa_expense";

    @Resource
    private BpmOaExpenseMapper expenseMapper;
    @Resource
    private BpmOaExpenseItemMapper itemMapper;
    @Resource
    private BpmProcessInstanceApi processInstanceApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createExpense(Long userId, BpmOaExpenseDO expense, List<BpmOaExpenseItemDO> items) {
        // 设置申请人和状态
        expense.setUserId(userId);
        expense.setStatus(0); // 草稿
        // 计算总金额
        BigDecimal totalAmount = items.stream()
                .map(BpmOaExpenseItemDO::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        expense.setTotalAmount(totalAmount);
        // 生成报销单号
        expense.setExpenseNo("BX" + System.currentTimeMillis());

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
        if (existing.getStatus() != 0 && existing.getStatus() != 3) {
            throw exception(OA_EXPENSE_NOT_EXISTS); // 实际可增加专用错误码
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
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExpense(Long id) {
        BpmOaExpenseDO expense = expenseMapper.selectById(id);
        if (expense == null) {
            throw exception(OA_EXPENSE_NOT_EXISTS);
        }
        // 只允许草稿状态删除
        if (expense.getStatus() != 0) {
            throw exception(OA_EXPENSE_NOT_EXISTS);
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
