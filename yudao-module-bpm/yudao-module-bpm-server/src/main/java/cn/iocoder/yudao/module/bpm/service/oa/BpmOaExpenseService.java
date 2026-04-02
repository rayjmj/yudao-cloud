package cn.iocoder.yudao.module.bpm.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.*;
import java.util.List;

public interface BpmOaExpenseService {
    Long createExpense(Long userId, BpmOaExpenseDO expense, List<BpmOaExpenseItemDO> items);
    void updateExpense(BpmOaExpenseDO expense, List<BpmOaExpenseItemDO> items);
    void submitExpense(Long id, Long userId);
    void updateExpenseStatus(Long id, Integer status);
    void deleteExpense(Long id);
    BpmOaExpenseDO getExpense(Long id);
    PageResult<BpmOaExpenseDO> getExpensePage(Integer pageNo, Integer pageSize, Long userId, Integer status);
    List<BpmOaExpenseItemDO> getExpenseItemList(Long expenseId);
}
