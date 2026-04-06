package cn.iocoder.yudao.module.erp.api.finance;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.api.finance.dto.ErpIntegratedJournalCreateReqDTO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntrySaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpChartOfAccountDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalPeriodDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFiscalPeriodMapper;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.finance.ErpChartOfAccountService;
import cn.iocoder.yudao.module.erp.service.finance.ErpJournalEntryService;
import cn.iocoder.yudao.module.erp.service.finance.ErpBudgetService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * OA / HR 集成凭证
 */
@RestController
@Validated
@Slf4j
public class ErpOaFinanceApiImpl implements ErpOaFinanceApi {

    private static final String DEFAULT_CREDIT_CODE = "1002";

    @Resource
    private ErpJournalEntryService journalEntryService;
    @Resource
    private ErpChartOfAccountService chartOfAccountService;
    @Resource
    private ErpFiscalPeriodMapper fiscalPeriodMapper;
    @Resource
    private ErpBudgetService budgetService;

    @Override
    public CommonResult<Long> createIntegratedJournal(ErpIntegratedJournalCreateReqDTO dto) {
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("金额必须大于 0");
        }
        String creditCode = StrUtil.blankToDefault(dto.getCreditAccountCode(), DEFAULT_CREDIT_CODE);
        ErpChartOfAccountDO creditAccount = chartOfAccountService.getByAccountCode(creditCode);
        if (creditAccount == null) {
            log.warn("[createIntegratedJournal][贷方科目编码({})未初始化，无法生成凭证]", creditCode);
            throw new IllegalStateException("贷方科目未初始化: " + creditCode);
        }

        ErpFiscalPeriodDO period = fiscalPeriodMapper.selectByDate(dto.getPostingDate());
        if (period == null) {
            throw new IllegalStateException("未找到记账日期对应的会计期间: " + dto.getPostingDate());
        }

        BigDecimal amt = dto.getAmount();
        List<ErpJournalEntrySaveReqVO.Item> items = new ArrayList<>();
        ErpJournalEntrySaveReqVO.Item debit = new ErpJournalEntrySaveReqVO.Item();
        debit.setAccountId(dto.getDebitAccountId());
        debit.setDebitAmount(amt);
        debit.setCreditAmount(BigDecimal.ZERO);
        debit.setCostCenterId(dto.getCostCenterId());
        debit.setSummary(StrUtil.blankToDefault(dto.getRemark(), dto.getSourceType() + "-" + dto.getSourceId()));
        debit.setSort(0);
        items.add(debit);

        ErpJournalEntrySaveReqVO.Item credit = new ErpJournalEntrySaveReqVO.Item();
        credit.setAccountId(creditAccount.getId());
        credit.setDebitAmount(BigDecimal.ZERO);
        credit.setCreditAmount(amt);
        credit.setCostCenterId(dto.getCostCenterId());
        credit.setSummary(StrUtil.blankToDefault(dto.getRemark(), dto.getSourceType() + "-" + dto.getSourceId()));
        credit.setSort(1);
        items.add(credit);

        ErpJournalEntrySaveReqVO saveReqVO = new ErpJournalEntrySaveReqVO();
        saveReqVO.setVoucherType(1);
        saveReqVO.setPostingDate(dto.getPostingDate());
        saveReqVO.setFiscalYearId(period.getFiscalYearId());
        saveReqVO.setFiscalPeriodId(period.getId());
        saveReqVO.setRemark("[" + dto.getSourceType() + "] id=" + dto.getSourceId());
        saveReqVO.setItems(items);

        Long journalId = journalEntryService.createJournalEntry(saveReqVO);
        journalEntryService.updateJournalEntryStatus(journalId, ErpAuditStatus.APPROVE.getStatus());
        log.info("[createIntegratedJournal][source={}/{} journalId={}]", dto.getSourceType(), dto.getSourceId(), journalId);
        return success(journalId);
    }

    @Override
    public CommonResult<Boolean> checkBudget(Integer bizType, Long accountId, BigDecimal amount) {
        boolean ok = budgetService.checkBudget(bizType, accountId, amount, null);
        return success(ok);
    }

}
