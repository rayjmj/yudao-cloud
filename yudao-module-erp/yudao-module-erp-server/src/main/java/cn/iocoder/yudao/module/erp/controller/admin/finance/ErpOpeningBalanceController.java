package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.opening.ErpOpeningBalanceRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.opening.ErpOpeningBalanceSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpChartOfAccountDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpGlEntryDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpChartOfAccountService;
import cn.iocoder.yudao.module.erp.service.finance.ErpGlEntryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.GL_ENTRY_DEBIT_CREDIT_NOT_EQUAL;

@Tag(name = "管理后台 - ERP 期初余额")
@RestController
@RequestMapping("/erp/opening-balance")
@Validated
public class ErpOpeningBalanceController {

    @Resource
    private ErpGlEntryService glEntryService;
    @Resource
    private ErpChartOfAccountService chartOfAccountService;

    @GetMapping("/list")
    @Operation(summary = "获得期初余额列表")
    @Parameter(name = "fiscalYearId", description = "会计年度编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:opening-balance:query')")
    public CommonResult<List<ErpOpeningBalanceRespVO>> getOpeningBalanceList(
            @RequestParam("fiscalYearId") Long fiscalYearId) {
        // 查询 voucherType=opening_balance 的 GL Entry
        List<ErpGlEntryDO> entries = glEntryService.getEntriesByVoucher("opening_balance", fiscalYearId);
        if (entries.isEmpty()) {
            return success(Collections.emptyList());
        }
        // 按科目汇总
        Map<Long, BigDecimal> debitMap = new HashMap<>();
        Map<Long, BigDecimal> creditMap = new HashMap<>();
        for (ErpGlEntryDO entry : entries) {
            debitMap.merge(entry.getAccountId(),
                    entry.getDebitAmount() != null ? entry.getDebitAmount() : BigDecimal.ZERO, BigDecimal::add);
            creditMap.merge(entry.getAccountId(),
                    entry.getCreditAmount() != null ? entry.getCreditAmount() : BigDecimal.ZERO, BigDecimal::add);
        }
        // 查科目信息
        Set<Long> accountIds = new HashSet<>();
        accountIds.addAll(debitMap.keySet());
        accountIds.addAll(creditMap.keySet());
        Map<Long, ErpChartOfAccountDO> accountMap = chartOfAccountService.getChartOfAccountMap(accountIds);

        List<ErpOpeningBalanceRespVO> result = new ArrayList<>();
        for (Long accountId : accountIds) {
            ErpChartOfAccountDO account = accountMap.get(accountId);
            if (account == null) continue;
            ErpOpeningBalanceRespVO vo = new ErpOpeningBalanceRespVO();
            vo.setAccountId(accountId);
            vo.setAccountCode(account.getAccountCode());
            vo.setAccountName(account.getAccountName());
            vo.setRootType(account.getRootType());
            vo.setDebitAmount(debitMap.getOrDefault(accountId, BigDecimal.ZERO));
            vo.setCreditAmount(creditMap.getOrDefault(accountId, BigDecimal.ZERO));
            result.add(vo);
        }
        result.sort(Comparator.comparing(ErpOpeningBalanceRespVO::getAccountCode));
        return success(result);
    }

    @PostMapping("/import")
    @Operation(summary = "导入期初余额")
    @PreAuthorize("@ss.hasPermission('erp:opening-balance:create')")
    public CommonResult<Boolean> importOpeningBalance(@Valid @RequestBody ErpOpeningBalanceSaveReqVO reqVO) {
        // 1. 校验借贷平衡
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        for (ErpOpeningBalanceSaveReqVO.Item item : reqVO.getItems()) {
            totalDebit = totalDebit.add(item.getDebitAmount() != null ? item.getDebitAmount() : BigDecimal.ZERO);
            totalCredit = totalCredit.add(item.getCreditAmount() != null ? item.getCreditAmount() : BigDecimal.ZERO);
        }
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw exception(GL_ENTRY_DEBIT_CREDIT_NOT_EQUAL, totalDebit.toPlainString(), totalCredit.toPlainString());
        }

        // 2. 先删除该年度已有的期初余额 GL Entry（红冲）
        List<ErpGlEntryDO> existingEntries = glEntryService.getEntriesByVoucher("opening_balance", reqVO.getFiscalYearId());
        if (!existingEntries.isEmpty()) {
            glEntryService.reverseEntries("opening_balance", reqVO.getFiscalYearId());
        }

        // 3. 创建新的 GL Entry
        List<ErpGlEntryDO> newEntries = new ArrayList<>();
        for (ErpOpeningBalanceSaveReqVO.Item item : reqVO.getItems()) {
            BigDecimal debit = item.getDebitAmount() != null ? item.getDebitAmount() : BigDecimal.ZERO;
            BigDecimal credit = item.getCreditAmount() != null ? item.getCreditAmount() : BigDecimal.ZERO;
            if (debit.compareTo(BigDecimal.ZERO) == 0 && credit.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            ErpGlEntryDO entry = ErpGlEntryDO.builder()
                    .postingDate(java.time.LocalDate.of(2000, 1, 1)) // 期初日期：使用极早日期
                    .accountId(item.getAccountId())
                    .debitAmount(debit)
                    .creditAmount(credit)
                    .voucherType("opening_balance")
                    .voucherId(reqVO.getFiscalYearId())
                    .voucherNo("OB-" + reqVO.getFiscalYearId())
                    .fiscalYearId(reqVO.getFiscalYearId())
                    .remark("期初余额")
                    .isReversed(false)
                    .build();
            newEntries.add(entry);
        }
        if (!newEntries.isEmpty()) {
            glEntryService.createEntries(newEntries);
        }
        return success(true);
    }

}
