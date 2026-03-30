package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpJournalEntryItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface ErpJournalEntryItemMapper extends BaseMapperX<ErpJournalEntryItemDO> {

    default List<ErpJournalEntryItemDO> selectListByJournalEntryId(Long journalEntryId) {
        return selectList(new LambdaQueryWrapperX<ErpJournalEntryItemDO>()
                .eq(ErpJournalEntryItemDO::getJournalEntryId, journalEntryId)
                .orderByAsc(ErpJournalEntryItemDO::getSort));
    }

    default List<ErpJournalEntryItemDO> selectListByJournalEntryIds(Collection<Long> journalEntryIds) {
        return selectList(new LambdaQueryWrapperX<ErpJournalEntryItemDO>()
                .in(ErpJournalEntryItemDO::getJournalEntryId, journalEntryIds));
    }

    default void deleteByJournalEntryId(Long journalEntryId) {
        delete(new LambdaQueryWrapperX<ErpJournalEntryItemDO>()
                .eq(ErpJournalEntryItemDO::getJournalEntryId, journalEntryId));
    }

}
