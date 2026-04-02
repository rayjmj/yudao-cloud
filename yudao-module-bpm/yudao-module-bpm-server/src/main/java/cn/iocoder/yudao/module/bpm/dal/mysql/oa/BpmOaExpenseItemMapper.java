package cn.iocoder.yudao.module.bpm.dal.mysql.oa;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaExpenseItemDO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface BpmOaExpenseItemMapper extends BaseMapperX<BpmOaExpenseItemDO> {
    default List<BpmOaExpenseItemDO> selectListByExpenseId(Long expenseId) {
        return selectList(BpmOaExpenseItemDO::getExpenseId, expenseId);
    }
    default void deleteByExpenseId(Long expenseId) {
        delete(BpmOaExpenseItemDO::getExpenseId, expenseId);
    }
}
