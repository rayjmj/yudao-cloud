package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntryPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntrySaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpJournalEntryDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpJournalEntryItemDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;

/**
 * ERP 记账凭证 Service 接口
 */
public interface ErpJournalEntryService {

    /**
     * 创建记账凭证
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createJournalEntry(@Valid ErpJournalEntrySaveReqVO createReqVO);

    /**
     * 更新记账凭证
     *
     * @param updateReqVO 更新信息
     */
    void updateJournalEntry(@Valid ErpJournalEntrySaveReqVO updateReqVO);

    /**
     * 更新记账凭证状态（审核/反审核）
     *
     * @param id 编号
     * @param status 状态
     */
    void updateJournalEntryStatus(Long id, Integer status);

    /**
     * 删除记账凭证
     *
     * @param ids 编号数组
     */
    void deleteJournalEntry(List<Long> ids);

    /**
     * 获得记账凭证
     *
     * @param id 编号
     * @return 记账凭证
     */
    ErpJournalEntryDO getJournalEntry(Long id);

    /**
     * 获得记账凭证分页
     *
     * @param pageReqVO 分页查询
     * @return 记账凭证分页
     */
    PageResult<ErpJournalEntryDO> getJournalEntryPage(ErpJournalEntryPageReqVO pageReqVO);

    /**
     * 获得记账凭证的明细列表
     *
     * @param journalEntryId 凭证编号
     * @return 明细列表
     */
    List<ErpJournalEntryItemDO> getJournalEntryItemListByEntryId(Long journalEntryId);

    /**
     * 获得记账凭证的明细列表
     *
     * @param journalEntryIds 凭证编号集合
     * @return 明细列表
     */
    List<ErpJournalEntryItemDO> getJournalEntryItemListByEntryIds(Collection<Long> journalEntryIds);

}
