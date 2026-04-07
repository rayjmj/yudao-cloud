package cn.iocoder.yudao.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.glentry.ErpGlEntryPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.glentry.ErpGlEntryRespVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpChartOfAccountDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpGlEntryDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpGlEntryMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.GL_ENTRY_DEBIT_CREDIT_NOT_EQUAL;

/**
 * ERP 总账分录 Service 实现类
 *
 * 核心原则：总账分录不可变，只进不出。
 */
@Service
@Validated
public class ErpGlEntryServiceImpl implements ErpGlEntryService {

    @Resource
    private ErpGlEntryMapper glEntryMapper;
    @Resource
    private ErpChartOfAccountService chartOfAccountService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createEntries(List<ErpGlEntryDO> entries) {
        if (CollUtil.isEmpty(entries)) {
            return;
        }
        // 1. 校验借贷平衡
        validateDebitCreditBalance(entries);
        // 2. 批量插入
        glEntryMapper.insertBatch(entries);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reverseEntries(String voucherType, Long voucherId) {
        // 1. 查询原分录
        List<ErpGlEntryDO> originalEntries = glEntryMapper.selectListByVoucher(voucherType, voucherId);
        if (CollUtil.isEmpty(originalEntries)) {
            return;
        }
        // 2. 创建反向（红冲）分录：借贷互换
        List<ErpGlEntryDO> reversedEntries = new ArrayList<>();
        for (ErpGlEntryDO original : originalEntries) {
            ErpGlEntryDO reversed = ErpGlEntryDO.builder()
                    .postingDate(original.getPostingDate())
                    .accountId(original.getAccountId())
                    .debitAmount(original.getCreditAmount())   // 借贷互换
                    .creditAmount(original.getDebitAmount())   // 借贷互换
                    .voucherType(original.getVoucherType())
                    .voucherId(original.getVoucherId())
                    .voucherNo(original.getVoucherNo())
                    .fiscalYearId(original.getFiscalYearId())
                    .fiscalPeriodId(original.getFiscalPeriodId())
                    .costCenterId(original.getCostCenterId())
                    .remark("红冲: " + (original.getRemark() != null ? original.getRemark() : ""))
                    .isReversed(true)
                    .reversedEntryId(original.getId())
                    .build();
            reversedEntries.add(reversed);
        }
        // 3. 批量插入红冲分录（红冲分录本身也满足借贷平衡）
        glEntryMapper.insertBatch(reversedEntries);
    }

    @Override
    public List<ErpGlEntryDO> getEntriesByVoucher(String voucherType, Long voucherId) {
        return glEntryMapper.selectListByVoucher(voucherType, voucherId);
    }

    @Override
    public List<ErpGlEntryDO> getEntriesByAccountAndPeriod(Long accountId, Long fiscalPeriodId) {
        return glEntryMapper.selectListByAccountAndPeriod(accountId, fiscalPeriodId);
    }

    @Override
    public BigDecimal getAccountBalance(Long accountId, Long fiscalPeriodId) {
        List<ErpGlEntryDO> entries = glEntryMapper.selectListByAccountAndPeriod(accountId, fiscalPeriodId);
        return calculateBalance(entries);
    }

    @Override
    public BigDecimal getAccountBalanceByDateRange(Long accountId, LocalDate startDate, LocalDate endDate) {
        List<ErpGlEntryDO> entries = glEntryMapper.selectListByDateRange(startDate, endDate);
        // 过滤到指定科目
        List<ErpGlEntryDO> filtered = entries.stream()
                .filter(e -> accountId.equals(e.getAccountId()))
                .toList();
        return calculateBalance(filtered);
    }

    @Override
    public List<ErpGlEntryDO> getEntriesByFiscalYear(Long fiscalYearId) {
        return glEntryMapper.selectListByFiscalYear(fiscalYearId);
    }

    @Override
    public boolean hasEntriesByAccountId(Long accountId) {
        return glEntryMapper.selectCountByAccountId(accountId) > 0;
    }

    @Override
    public PageResult<ErpGlEntryRespVO> getGlEntryPage(ErpGlEntryPageReqVO pageReqVO) {
        PageResult<ErpGlEntryDO> page = glEntryMapper.selectPage(pageReqVO);
        if (CollUtil.isEmpty(page.getList())) {
            return new PageResult<>(List.of(), page.getTotal());
        }
        Map<Long, ErpChartOfAccountDO> accountMap =
                chartOfAccountService.getChartOfAccountMap(convertSet(page.getList(), ErpGlEntryDO::getAccountId));
        List<ErpGlEntryRespVO> list = new ArrayList<>(page.getList().size());
        for (ErpGlEntryDO entry : page.getList()) {
            ErpGlEntryRespVO vo = BeanUtils.toBean(entry, ErpGlEntryRespVO.class);
            ErpChartOfAccountDO acc = accountMap.get(entry.getAccountId());
            if (acc != null) {
                vo.setAccountCode(acc.getAccountCode());
                vo.setAccountName(acc.getAccountName());
            }
            list.add(vo);
        }
        return new PageResult<>(list, page.getTotal());
    }

    // ========== 私有方法 ==========

    /**
     * 校验借贷平衡：SUM(debit) == SUM(credit)
     */
    private void validateDebitCreditBalance(List<ErpGlEntryDO> entries) {
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        for (ErpGlEntryDO entry : entries) {
            totalDebit = totalDebit.add(entry.getDebitAmount() != null ? entry.getDebitAmount() : BigDecimal.ZERO);
            totalCredit = totalCredit.add(entry.getCreditAmount() != null ? entry.getCreditAmount() : BigDecimal.ZERO);
        }
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw exception(GL_ENTRY_DEBIT_CREDIT_NOT_EQUAL, totalDebit, totalCredit);
        }
    }

    /**
     * 计算余额 = SUM(debit) - SUM(credit)
     */
    private BigDecimal calculateBalance(List<ErpGlEntryDO> entries) {
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        for (ErpGlEntryDO entry : entries) {
            totalDebit = totalDebit.add(entry.getDebitAmount() != null ? entry.getDebitAmount() : BigDecimal.ZERO);
            totalCredit = totalCredit.add(entry.getCreditAmount() != null ? entry.getCreditAmount() : BigDecimal.ZERO);
        }
        return totalDebit.subtract(totalCredit);
    }

}
