package cn.iocoder.yudao.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntryPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntrySaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpGlEntryDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpJournalEntryDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpJournalEntryItemDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpJournalEntryItemMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpJournalEntryMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import jakarta.annotation.Resource;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

/**
 * ERP 记账凭证 Service 实现类
 */
@Service
@Validated
public class ErpJournalEntryServiceImpl implements ErpJournalEntryService {

    @Resource
    private ErpJournalEntryMapper journalEntryMapper;
    @Resource
    private ErpJournalEntryItemMapper journalEntryItemMapper;
    @Resource
    private ErpNoRedisDAO noRedisDAO;
    @Resource
    private ErpGlEntryService glEntryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createJournalEntry(ErpJournalEntrySaveReqVO createReqVO) {
        // 1. 校验分录明细
        List<ErpJournalEntrySaveReqVO.Item> items = createReqVO.getItems();
        if (CollUtil.isEmpty(items)) {
            throw exception(JOURNAL_ENTRY_ITEMS_EMPTY);
        }
        // 2. 计算合计
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        for (ErpJournalEntrySaveReqVO.Item item : items) {
            totalDebit = totalDebit.add(item.getDebitAmount() != null ? item.getDebitAmount() : BigDecimal.ZERO);
            totalCredit = totalCredit.add(item.getCreditAmount() != null ? item.getCreditAmount() : BigDecimal.ZERO);
        }
        // 3. 校验借贷平衡
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw exception(GL_ENTRY_DEBIT_CREDIT_NOT_EQUAL, totalDebit, totalCredit);
        }
        // 4. 生成凭证编号
        String no = noRedisDAO.generate(ErpNoRedisDAO.JOURNAL_ENTRY_NO_PREFIX);
        // 5. 插入凭证主表
        ErpJournalEntryDO journalEntry = BeanUtils.toBean(createReqVO, ErpJournalEntryDO.class);
        journalEntry.setNo(no);
        journalEntry.setTotalDebit(totalDebit);
        journalEntry.setTotalCredit(totalCredit);
        journalEntry.setStatus(ErpAuditStatus.PROCESS.getStatus());
        journalEntryMapper.insert(journalEntry);
        // 6. 插入分录明细
        List<ErpJournalEntryItemDO> itemDOs = new ArrayList<>();
        int sort = 0;
        for (ErpJournalEntrySaveReqVO.Item item : items) {
            ErpJournalEntryItemDO itemDO = BeanUtils.toBean(item, ErpJournalEntryItemDO.class);
            itemDO.setJournalEntryId(journalEntry.getId());
            itemDO.setSort(item.getSort() != null ? item.getSort() : sort++);
            itemDOs.add(itemDO);
        }
        journalEntryItemMapper.insertBatch(itemDOs);
        return journalEntry.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJournalEntry(ErpJournalEntrySaveReqVO updateReqVO) {
        // 1. 校验存在
        ErpJournalEntryDO existing = validateJournalEntryExists(updateReqVO.getId());
        // 2. 已审核不可修改
        if (ErpAuditStatus.APPROVE.getStatus().equals(existing.getStatus())) {
            throw exception(JOURNAL_ENTRY_UPDATE_FAIL_APPROVE, existing.getNo());
        }
        // 3. 校验分录明细
        List<ErpJournalEntrySaveReqVO.Item> items = updateReqVO.getItems();
        if (CollUtil.isEmpty(items)) {
            throw exception(JOURNAL_ENTRY_ITEMS_EMPTY);
        }
        // 4. 计算合计 + 校验借贷平衡
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        for (ErpJournalEntrySaveReqVO.Item item : items) {
            totalDebit = totalDebit.add(item.getDebitAmount() != null ? item.getDebitAmount() : BigDecimal.ZERO);
            totalCredit = totalCredit.add(item.getCreditAmount() != null ? item.getCreditAmount() : BigDecimal.ZERO);
        }
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw exception(GL_ENTRY_DEBIT_CREDIT_NOT_EQUAL, totalDebit, totalCredit);
        }
        // 5. 更新凭证主表
        ErpJournalEntryDO updateObj = BeanUtils.toBean(updateReqVO, ErpJournalEntryDO.class);
        updateObj.setTotalDebit(totalDebit);
        updateObj.setTotalCredit(totalCredit);
        journalEntryMapper.updateById(updateObj);
        // 6. 重建分录明细
        journalEntryItemMapper.deleteByJournalEntryId(updateReqVO.getId());
        List<ErpJournalEntryItemDO> itemDOs = new ArrayList<>();
        int sort = 0;
        for (ErpJournalEntrySaveReqVO.Item item : items) {
            ErpJournalEntryItemDO itemDO = BeanUtils.toBean(item, ErpJournalEntryItemDO.class);
            itemDO.setId(null); // 新建
            itemDO.setJournalEntryId(updateReqVO.getId());
            itemDO.setSort(item.getSort() != null ? item.getSort() : sort++);
            itemDOs.add(itemDO);
        }
        journalEntryItemMapper.insertBatch(itemDOs);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJournalEntryStatus(Long id, Integer status) {
        ErpJournalEntryDO existing = validateJournalEntryExists(id);
        // 审核
        if (ErpAuditStatus.APPROVE.getStatus().equals(status)) {
            if (!ErpAuditStatus.PROCESS.getStatus().equals(existing.getStatus())) {
                throw exception(JOURNAL_ENTRY_APPROVE_FAIL);
            }
            // 写入 GL Entry
            List<ErpJournalEntryItemDO> items = journalEntryItemMapper.selectListByJournalEntryId(id);
            List<ErpGlEntryDO> glEntries = new ArrayList<>();
            for (ErpJournalEntryItemDO item : items) {
                glEntries.add(ErpGlEntryDO.builder()
                        .postingDate(existing.getPostingDate())
                        .accountId(item.getAccountId())
                        .debitAmount(item.getDebitAmount())
                        .creditAmount(item.getCreditAmount())
                        .voucherType("journal_entry")
                        .voucherId(existing.getId())
                        .voucherNo(existing.getNo())
                        .fiscalYearId(existing.getFiscalYearId())
                        .fiscalPeriodId(existing.getFiscalPeriodId())
                        .costCenterId(item.getCostCenterId())
                        .remark(item.getSummary())
                        .isReversed(false)
                        .build());
            }
            glEntryService.createEntries(glEntries);
            // 更新状态
            journalEntryMapper.updateById(ErpJournalEntryDO.builder()
                    .id(id)
                    .status(ErpAuditStatus.APPROVE.getStatus())
                    .auditorId(getLoginUserId())
                    .auditTime(LocalDateTime.now())
                    .build());
        }
        // 反审核
        else if (ErpAuditStatus.PROCESS.getStatus().equals(status)) {
            if (!ErpAuditStatus.APPROVE.getStatus().equals(existing.getStatus())) {
                throw exception(JOURNAL_ENTRY_PROCESS_FAIL);
            }
            // 红冲 GL Entry（而非删除）
            glEntryService.reverseEntries("journal_entry", id);
            // 更新状态
            journalEntryMapper.updateById(ErpJournalEntryDO.builder()
                    .id(id)
                    .status(ErpAuditStatus.PROCESS.getStatus())
                    .build());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteJournalEntry(List<Long> ids) {
        for (Long id : ids) {
            ErpJournalEntryDO existing = validateJournalEntryExists(id);
            if (ErpAuditStatus.APPROVE.getStatus().equals(existing.getStatus())) {
                throw exception(JOURNAL_ENTRY_DELETE_FAIL_APPROVE, existing.getNo());
            }
            // 删除明细
            journalEntryItemMapper.deleteByJournalEntryId(id);
            // 删除主表
            journalEntryMapper.deleteById(id);
        }
    }

    @Override
    public ErpJournalEntryDO getJournalEntry(Long id) {
        return journalEntryMapper.selectById(id);
    }

    @Override
    public PageResult<ErpJournalEntryDO> getJournalEntryPage(ErpJournalEntryPageReqVO pageReqVO) {
        return journalEntryMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ErpJournalEntryItemDO> getJournalEntryItemListByEntryId(Long journalEntryId) {
        return journalEntryItemMapper.selectListByJournalEntryId(journalEntryId);
    }

    @Override
    public List<ErpJournalEntryItemDO> getJournalEntryItemListByEntryIds(Collection<Long> journalEntryIds) {
        return journalEntryItemMapper.selectListByJournalEntryIds(journalEntryIds);
    }

    // ========== 私有方法 ==========

    private ErpJournalEntryDO validateJournalEntryExists(Long id) {
        ErpJournalEntryDO journalEntry = journalEntryMapper.selectById(id);
        if (journalEntry == null) {
            throw exception(JOURNAL_ENTRY_NOT_EXISTS);
        }
        return journalEntry;
    }

}
