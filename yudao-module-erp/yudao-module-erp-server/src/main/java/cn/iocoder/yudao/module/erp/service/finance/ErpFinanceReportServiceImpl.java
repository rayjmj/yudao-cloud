package cn.iocoder.yudao.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntrySaveReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.report.*;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpChartOfAccountDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalPeriodDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpGlEntryDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpPeriodClosingDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpPeriodClosingMapper;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
public class ErpFinanceReportServiceImpl implements ErpFinanceReportService {

    @Resource
    private ErpGlEntryService glEntryService;
    @Resource
    private ErpChartOfAccountService chartOfAccountService;
    @Resource
    private ErpFiscalYearService fiscalYearService;
    @Resource
    private ErpJournalEntryService journalEntryService;
    @Resource
    private ErpPeriodClosingMapper periodClosingMapper;

    @Override
    public List<ErpAccountBalanceRespVO> getAccountBalanceReport(Long fiscalYearId, LocalDate endDate) {
        // 1. 查询该年度所有 GL Entry
        List<ErpGlEntryDO> entries = glEntryService.getEntriesByFiscalYear(fiscalYearId);
        // 按截止日期过滤
        if (endDate != null) {
            entries = entries.stream()
                    .filter(e -> !e.getPostingDate().isAfter(endDate))
                    .toList();
        }
        // 2. 按科目汇总
        Map<Long, BigDecimal> debitMap = new HashMap<>();
        Map<Long, BigDecimal> creditMap = new HashMap<>();
        for (ErpGlEntryDO entry : entries) {
            debitMap.merge(entry.getAccountId(),
                    entry.getDebitAmount() != null ? entry.getDebitAmount() : BigDecimal.ZERO, BigDecimal::add);
            creditMap.merge(entry.getAccountId(),
                    entry.getCreditAmount() != null ? entry.getCreditAmount() : BigDecimal.ZERO, BigDecimal::add);
        }
        // 3. 查询科目信息
        Set<Long> allAccountIds = new HashSet<>();
        allAccountIds.addAll(debitMap.keySet());
        allAccountIds.addAll(creditMap.keySet());
        Map<Long, ErpChartOfAccountDO> accountMap = chartOfAccountService.getChartOfAccountMap(allAccountIds);
        // 4. 组装结果
        List<ErpAccountBalanceRespVO> result = new ArrayList<>();
        for (Long accountId : allAccountIds) {
            ErpChartOfAccountDO account = accountMap.get(accountId);
            if (account == null) {
                continue;
            }
            BigDecimal totalDebit = debitMap.getOrDefault(accountId, BigDecimal.ZERO);
            BigDecimal totalCredit = creditMap.getOrDefault(accountId, BigDecimal.ZERO);
            BigDecimal balance = totalDebit.subtract(totalCredit);

            ErpAccountBalanceRespVO vo = new ErpAccountBalanceRespVO();
            vo.setAccountId(accountId);
            vo.setAccountCode(account.getAccountCode());
            vo.setAccountName(account.getAccountName());
            vo.setRootType(account.getRootType());
            vo.setBalanceDirection(account.getBalanceDirection());
            vo.setTotalDebit(totalDebit);
            vo.setTotalCredit(totalCredit);
            vo.setBalance(balance.abs());
            vo.setBalanceDirectionDisplay(balance.compareTo(BigDecimal.ZERO) >= 0 ? "借" : "贷");
            result.add(vo);
        }
        // 5. 按科目编码排序
        result.sort(Comparator.comparing(ErpAccountBalanceRespVO::getAccountCode));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long executePeriodClosing(Long fiscalPeriodId) {
        // 1. 校验期间是否已结转
        ErpPeriodClosingDO existing = periodClosingMapper.selectByFiscalPeriodId(fiscalPeriodId);
        if (existing != null) {
            throw exception(PERIOD_CLOSING_ALREADY_CLOSED, fiscalPeriodId.toString());
        }
        // 2. 查询期间信息
        ErpFiscalPeriodDO period = findFiscalPeriod(fiscalPeriodId);
        if (period == null) {
            throw exception(FISCAL_PERIOD_NOT_EXISTS);
        }
        // 3. 查询该期间所有损益类科目的余额
        List<ErpChartOfAccountDO> allAccounts = chartOfAccountService.getChartOfAccountList(null);
        List<ErpChartOfAccountDO> plAccounts = allAccounts.stream()
                .filter(a -> a.getRootType() != null && a.getRootType() == 6) // 损益类
                .filter(a -> !Boolean.TRUE.equals(a.getIsGroup())) // 叶子科目
                .toList();

        // 4. 构建结转凭证明细
        List<ErpJournalEntrySaveReqVO.Item> closingItems = new ArrayList<>();
        // 查找"本年利润"科目
        ErpChartOfAccountDO profitAccount = chartOfAccountService.getByAccountCode("3103");
        if (profitAccount == null) {
            throw exception(CHART_OF_ACCOUNT_NOT_EXISTS);
        }
        BigDecimal totalProfitDebit = BigDecimal.ZERO;
        BigDecimal totalProfitCredit = BigDecimal.ZERO;
        int sort = 0;

        for (ErpChartOfAccountDO plAccount : plAccounts) {
            BigDecimal balance = glEntryService.getAccountBalance(plAccount.getId(), fiscalPeriodId);
            if (balance.compareTo(BigDecimal.ZERO) == 0) {
                continue; // 无发生额，跳过
            }
            ErpJournalEntrySaveReqVO.Item item = new ErpJournalEntrySaveReqVO.Item();
            item.setAccountId(plAccount.getId());
            item.setSort(sort++);
            if ("income".equals(plAccount.getAccountType())) {
                BigDecimal amount = balance.abs();
                item.setDebitAmount(amount);
                item.setCreditAmount(BigDecimal.ZERO);
                totalProfitCredit = totalProfitCredit.add(amount);
            } else {
                BigDecimal amount = balance.abs();
                item.setDebitAmount(BigDecimal.ZERO);
                item.setCreditAmount(amount);
                totalProfitDebit = totalProfitDebit.add(amount);
            }
            item.setSummary("期末结转: " + plAccount.getAccountName());
            closingItems.add(item);
        }

        if (CollUtil.isEmpty(closingItems)) {
            return null;
        }

        // 5. 添加"本年利润"对应行
        ErpJournalEntrySaveReqVO.Item profitItem = new ErpJournalEntrySaveReqVO.Item();
        profitItem.setAccountId(profitAccount.getId());
        profitItem.setDebitAmount(totalProfitDebit);
        profitItem.setCreditAmount(totalProfitCredit);
        profitItem.setSummary("期末结转至本年利润");
        profitItem.setSort(sort);
        closingItems.add(profitItem);

        // 6. 创建结转凭证
        ErpJournalEntrySaveReqVO saveReqVO = new ErpJournalEntrySaveReqVO();
        saveReqVO.setVoucherType(4); // 转账凭证
        saveReqVO.setPostingDate(period.getEndDate());
        saveReqVO.setFiscalYearId(period.getFiscalYearId());
        saveReqVO.setFiscalPeriodId(fiscalPeriodId);
        saveReqVO.setRemark("期末结转 - " + period.getName());
        saveReqVO.setItems(closingItems);
        Long journalEntryId = journalEntryService.createJournalEntry(saveReqVO);

        // 7. 自动审核（写入 GL Entry）
        journalEntryService.updateJournalEntryStatus(journalEntryId,
                cn.iocoder.yudao.module.erp.enums.ErpAuditStatus.APPROVE.getStatus());

        // 8. 记录期末结转
        ErpPeriodClosingDO closing = ErpPeriodClosingDO.builder()
                .fiscalYearId(period.getFiscalYearId())
                .fiscalPeriodId(fiscalPeriodId)
                .closingDate(period.getEndDate())
                .status(20) // 已结转
                .closingEntryId(journalEntryId)
                .remark("期末结转 - " + period.getName())
                .build();
        periodClosingMapper.insert(closing);

        return journalEntryId;
    }

    @Override
    public List<ErpTrialBalanceRespVO> getTrialBalanceReport(Long fiscalYearId, LocalDate startDate, LocalDate endDate) {
        // 1. 查询全年 GL Entry
        List<ErpGlEntryDO> allEntries = glEntryService.getEntriesByFiscalYear(fiscalYearId);
        // 2. 查询所有非组科目
        List<ErpChartOfAccountDO> accounts = chartOfAccountService.getChartOfAccountList(null).stream()
                .filter(a -> !Boolean.TRUE.equals(a.getIsGroup()))
                .toList();
        Map<Long, ErpChartOfAccountDO> accountMap = accounts.stream()
                .collect(Collectors.toMap(ErpChartOfAccountDO::getId, a -> a));

        // 3. 分期初和本期
        List<ErpGlEntryDO> openingEntries = allEntries.stream()
                .filter(e -> startDate != null && e.getPostingDate().isBefore(startDate))
                .toList();
        List<ErpGlEntryDO> periodEntries;
        if (startDate != null && endDate != null) {
            periodEntries = allEntries.stream()
                    .filter(e -> !e.getPostingDate().isBefore(startDate) && !e.getPostingDate().isAfter(endDate))
                    .toList();
        } else if (endDate != null) {
            periodEntries = allEntries.stream()
                    .filter(e -> !e.getPostingDate().isAfter(endDate))
                    .toList();
        } else {
            periodEntries = allEntries;
        }

        // 4. 汇总
        Map<Long, BigDecimal> openingDebitMap = sumByAccount(openingEntries, true);
        Map<Long, BigDecimal> openingCreditMap = sumByAccount(openingEntries, false);
        Map<Long, BigDecimal> periodDebitMap = sumByAccount(periodEntries, true);
        Map<Long, BigDecimal> periodCreditMap = sumByAccount(periodEntries, false);

        // 5. 组装结果
        Set<Long> activeAccountIds = new HashSet<>();
        activeAccountIds.addAll(openingDebitMap.keySet());
        activeAccountIds.addAll(openingCreditMap.keySet());
        activeAccountIds.addAll(periodDebitMap.keySet());
        activeAccountIds.addAll(periodCreditMap.keySet());

        List<ErpTrialBalanceRespVO> result = new ArrayList<>();
        for (Long accountId : activeAccountIds) {
            ErpChartOfAccountDO account = accountMap.get(accountId);
            if (account == null) {
                continue;
            }
            ErpTrialBalanceRespVO vo = new ErpTrialBalanceRespVO();
            vo.setAccountId(accountId);
            vo.setAccountCode(account.getAccountCode());
            vo.setAccountName(account.getAccountName());
            vo.setRootType(account.getRootType());

            BigDecimal od = openingDebitMap.getOrDefault(accountId, BigDecimal.ZERO);
            BigDecimal oc = openingCreditMap.getOrDefault(accountId, BigDecimal.ZERO);
            BigDecimal pd = periodDebitMap.getOrDefault(accountId, BigDecimal.ZERO);
            BigDecimal pc = periodCreditMap.getOrDefault(accountId, BigDecimal.ZERO);

            // 期初余额展示：根据余额方向分借贷方
            BigDecimal openingBalance = od.subtract(oc);
            if (openingBalance.compareTo(BigDecimal.ZERO) >= 0) {
                vo.setOpeningDebit(openingBalance);
                vo.setOpeningCredit(BigDecimal.ZERO);
            } else {
                vo.setOpeningDebit(BigDecimal.ZERO);
                vo.setOpeningCredit(openingBalance.abs());
            }

            vo.setPeriodDebit(pd);
            vo.setPeriodCredit(pc);

            // 期末余额
            BigDecimal closingBalance = openingBalance.add(pd).subtract(pc);
            if (closingBalance.compareTo(BigDecimal.ZERO) >= 0) {
                vo.setClosingDebit(closingBalance);
                vo.setClosingCredit(BigDecimal.ZERO);
            } else {
                vo.setClosingDebit(BigDecimal.ZERO);
                vo.setClosingCredit(closingBalance.abs());
            }

            result.add(vo);
        }
        result.sort(Comparator.comparing(ErpTrialBalanceRespVO::getAccountCode));
        return result;
    }

    @Override
    @Cacheable(value = "erp:finance:report:profit", key = "#fiscalYearId + ':' + #startDate + ':' + #endDate", unless = "#result == null")
    public ErpProfitLossRespVO getProfitLossReport(Long fiscalYearId, LocalDate startDate, LocalDate endDate) {
        // 1. 查询本期 GL Entry
        List<ErpGlEntryDO> entries = glEntryService.getEntriesByFiscalYear(fiscalYearId);
        if (startDate != null) {
            entries = entries.stream().filter(e -> !e.getPostingDate().isBefore(startDate)).toList();
        }
        if (endDate != null) {
            entries = entries.stream().filter(e -> !e.getPostingDate().isAfter(endDate)).toList();
        }

        // 2. 查询所有损益类叶子科目
        List<ErpChartOfAccountDO> allAccounts = chartOfAccountService.getChartOfAccountList(null);
        Map<Long, ErpChartOfAccountDO> accountMap = allAccounts.stream()
                .collect(Collectors.toMap(ErpChartOfAccountDO::getId, a -> a));
        List<ErpChartOfAccountDO> plAccounts = allAccounts.stream()
                .filter(a -> a.getRootType() != null && a.getRootType() == 6)
                .filter(a -> !Boolean.TRUE.equals(a.getIsGroup()))
                .toList();
        Set<Long> plAccountIds = plAccounts.stream().map(ErpChartOfAccountDO::getId).collect(Collectors.toSet());

        // 3. 按科目汇总损益类 GL Entry
        Map<Long, BigDecimal> debitMap = new HashMap<>();
        Map<Long, BigDecimal> creditMap = new HashMap<>();
        for (ErpGlEntryDO entry : entries) {
            if (!plAccountIds.contains(entry.getAccountId())) {
                continue;
            }
            debitMap.merge(entry.getAccountId(),
                    entry.getDebitAmount() != null ? entry.getDebitAmount() : BigDecimal.ZERO, BigDecimal::add);
            creditMap.merge(entry.getAccountId(),
                    entry.getCreditAmount() != null ? entry.getCreditAmount() : BigDecimal.ZERO, BigDecimal::add);
        }

        // 4. 按收入/费用分组
        List<ErpProfitLossRespVO.Item> incomeItems = new ArrayList<>();
        List<ErpProfitLossRespVO.Item> expenseItems = new ArrayList<>();
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (ErpChartOfAccountDO account : plAccounts) {
            BigDecimal debit = debitMap.getOrDefault(account.getId(), BigDecimal.ZERO);
            BigDecimal credit = creditMap.getOrDefault(account.getId(), BigDecimal.ZERO);
            if (debit.compareTo(BigDecimal.ZERO) == 0 && credit.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            ErpProfitLossRespVO.Item item = new ErpProfitLossRespVO.Item();
            item.setAccountId(account.getId());
            item.setAccountCode(account.getAccountCode());
            item.setAccountName(account.getAccountName());
            item.setAccountType(account.getAccountType());

            if ("income".equals(account.getAccountType())) {
                BigDecimal amount = credit.subtract(debit); // 收入 = 贷方 - 借方
                item.setAmount(amount);
                incomeItems.add(item);
                totalIncome = totalIncome.add(amount);
            } else {
                BigDecimal amount = debit.subtract(credit); // 费用 = 借方 - 贷方
                item.setAmount(amount);
                expenseItems.add(item);
                // 区分营业成本和期间费用
                String code = account.getAccountCode();
                if (code.startsWith("6401") || code.startsWith("6402") || code.startsWith("6403")) {
                    totalCost = totalCost.add(amount);
                } else {
                    totalExpense = totalExpense.add(amount);
                }
            }
        }

        // 5. 计算利润
        incomeItems.sort(Comparator.comparing(ErpProfitLossRespVO.Item::getAccountCode));
        expenseItems.sort(Comparator.comparing(ErpProfitLossRespVO.Item::getAccountCode));

        ErpProfitLossRespVO result = new ErpProfitLossRespVO();
        result.setIncomeItems(incomeItems);
        result.setExpenseItems(expenseItems);
        result.setTotalIncome(totalIncome);
        result.setTotalCost(totalCost);
        result.setTotalExpense(totalExpense);
        result.setOperatingProfit(totalIncome.subtract(totalCost).subtract(totalExpense));
        result.setTotalProfit(result.getOperatingProfit()); // 简化：暂不区分营业外收支
        result.setNetProfit(result.getTotalProfit()); // 简化：暂不扣除所得税
        return result;
    }

    @Override
    @Cacheable(value = "erp:finance:report:balance", key = "#fiscalYearId + ':' + #endDate", unless = "#result == null")
    public ErpBalanceSheetRespVO getBalanceSheetReport(Long fiscalYearId, LocalDate endDate) {
        // 1. 查询 GL Entry
        List<ErpGlEntryDO> entries = glEntryService.getEntriesByFiscalYear(fiscalYearId);
        if (endDate != null) {
            entries = entries.stream().filter(e -> !e.getPostingDate().isAfter(endDate)).toList();
        }

        // 2. 查询科目
        List<ErpChartOfAccountDO> allAccounts = chartOfAccountService.getChartOfAccountList(null);
        Map<Long, ErpChartOfAccountDO> accountMap = allAccounts.stream()
                .filter(a -> !Boolean.TRUE.equals(a.getIsGroup()))
                .collect(Collectors.toMap(ErpChartOfAccountDO::getId, a -> a));

        // 3. 按科目汇总
        Map<Long, BigDecimal> debitMap = sumByAccount(entries, true);
        Map<Long, BigDecimal> creditMap = sumByAccount(entries, false);

        // 4. 按类型分组
        List<ErpBalanceSheetRespVO.Item> assetItems = new ArrayList<>();
        List<ErpBalanceSheetRespVO.Item> liabilityItems = new ArrayList<>();
        List<ErpBalanceSheetRespVO.Item> equityItems = new ArrayList<>();
        BigDecimal totalAsset = BigDecimal.ZERO;
        BigDecimal totalLiability = BigDecimal.ZERO;
        BigDecimal totalEquity = BigDecimal.ZERO;

        Set<Long> allAccountIds = new HashSet<>();
        allAccountIds.addAll(debitMap.keySet());
        allAccountIds.addAll(creditMap.keySet());

        for (Long accountId : allAccountIds) {
            ErpChartOfAccountDO account = accountMap.get(accountId);
            if (account == null || account.getRootType() == null) {
                continue;
            }
            BigDecimal debit = debitMap.getOrDefault(accountId, BigDecimal.ZERO);
            BigDecimal credit = creditMap.getOrDefault(accountId, BigDecimal.ZERO);

            ErpBalanceSheetRespVO.Item item = new ErpBalanceSheetRespVO.Item();
            item.setAccountId(accountId);
            item.setAccountCode(account.getAccountCode());
            item.setAccountName(account.getAccountName());

            switch (account.getRootType()) {
                case 1: // 资产
                case 5: // 成本（归入资产方）
                    BigDecimal assetBalance = debit.subtract(credit);
                    item.setBalance(assetBalance);
                    assetItems.add(item);
                    totalAsset = totalAsset.add(assetBalance);
                    break;
                case 2: // 负债
                    BigDecimal liabilityBalance = credit.subtract(debit);
                    item.setBalance(liabilityBalance);
                    liabilityItems.add(item);
                    totalLiability = totalLiability.add(liabilityBalance);
                    break;
                case 3: // 共同类 - 根据余额方向归类
                    BigDecimal commonBalance = debit.subtract(credit);
                    item.setBalance(commonBalance.abs());
                    if (commonBalance.compareTo(BigDecimal.ZERO) >= 0) {
                        assetItems.add(item);
                        totalAsset = totalAsset.add(commonBalance);
                    } else {
                        liabilityItems.add(item);
                        totalLiability = totalLiability.add(commonBalance.abs());
                    }
                    break;
                case 4: // 权益
                    BigDecimal equityBalance = credit.subtract(debit);
                    item.setBalance(equityBalance);
                    equityItems.add(item);
                    totalEquity = totalEquity.add(equityBalance);
                    break;
                // rootType=6 损益类不在资产负债表中（已通过期末结转到本年利润）
            }
        }

        assetItems.sort(Comparator.comparing(ErpBalanceSheetRespVO.Item::getAccountCode));
        liabilityItems.sort(Comparator.comparing(ErpBalanceSheetRespVO.Item::getAccountCode));
        equityItems.sort(Comparator.comparing(ErpBalanceSheetRespVO.Item::getAccountCode));

        ErpBalanceSheetRespVO result = new ErpBalanceSheetRespVO();
        result.setAssetItems(assetItems);
        result.setLiabilityItems(liabilityItems);
        result.setEquityItems(equityItems);
        result.setTotalAsset(totalAsset);
        result.setTotalLiability(totalLiability);
        result.setTotalEquity(totalEquity);
        result.setTotalLiabilityAndEquity(totalLiability.add(totalEquity));
        return result;
    }

    @Override
    public ErpCashFlowRespVO getCashFlowReport(Long fiscalYearId, LocalDate startDate, LocalDate endDate) {
        // 1. 查询本期 GL Entry
        List<ErpGlEntryDO> allEntries = glEntryService.getEntriesByFiscalYear(fiscalYearId);
        if (startDate != null) {
            allEntries = allEntries.stream().filter(e -> !e.getPostingDate().isBefore(startDate)).toList();
        }
        if (endDate != null) {
            allEntries = allEntries.stream().filter(e -> !e.getPostingDate().isAfter(endDate)).toList();
        }

        // 2. 获取科目信息
        List<ErpChartOfAccountDO> allAccounts = chartOfAccountService.getChartOfAccountList(null);
        Map<Long, ErpChartOfAccountDO> accountMap = allAccounts.stream()
                .collect(Collectors.toMap(ErpChartOfAccountDO::getId, a -> a));
        Set<Long> cashAccountIds = allAccounts.stream()
                .filter(a -> "cash".equals(a.getAccountType()) || "bank".equals(a.getAccountType()))
                .filter(a -> !Boolean.TRUE.equals(a.getIsGroup()))
                .map(ErpChartOfAccountDO::getId)
                .collect(Collectors.toSet());

        // 3. 找出涉及现金科目的凭证，分析对方科目
        // 按凭证分组
        Map<String, List<ErpGlEntryDO>> voucherGroupMap = allEntries.stream()
                .collect(Collectors.groupingBy(e -> e.getVoucherType() + ":" + e.getVoucherId()));

        Map<String, BigDecimal> operatingMap = new LinkedHashMap<>();
        Map<String, BigDecimal> investingMap = new LinkedHashMap<>();
        Map<String, BigDecimal> financingMap = new LinkedHashMap<>();

        for (Map.Entry<String, List<ErpGlEntryDO>> voucherGroup : voucherGroupMap.entrySet()) {
            List<ErpGlEntryDO> voucherEntries = voucherGroup.getValue();

            // 找出现金方分录和对方分录
            List<ErpGlEntryDO> cashEntries = voucherEntries.stream()
                    .filter(e -> cashAccountIds.contains(e.getAccountId()))
                    .toList();
            List<ErpGlEntryDO> counterEntries = voucherEntries.stream()
                    .filter(e -> !cashAccountIds.contains(e.getAccountId()))
                    .toList();

            if (cashEntries.isEmpty()) {
                continue; // 不涉及现金
            }

            // 计算现金净变动（借 - 贷）
            BigDecimal cashChange = BigDecimal.ZERO;
            for (ErpGlEntryDO ce : cashEntries) {
                BigDecimal d = ce.getDebitAmount() != null ? ce.getDebitAmount() : BigDecimal.ZERO;
                BigDecimal c = ce.getCreditAmount() != null ? ce.getCreditAmount() : BigDecimal.ZERO;
                cashChange = cashChange.add(d).subtract(c);
            }

            // 根据对方科目类型分类
            if (!counterEntries.isEmpty()) {
                ErpGlEntryDO mainCounter = counterEntries.get(0);
                ErpChartOfAccountDO counterAccount = accountMap.get(mainCounter.getAccountId());
                if (counterAccount != null) {
                    String itemName = counterAccount.getAccountName();
                    Integer rootType = counterAccount.getRootType();
                    String acctType = counterAccount.getAccountType();

                    if (rootType == 6) { // 损益类 → 经营活动
                        operatingMap.merge(itemName, cashChange, BigDecimal::add);
                    } else if (rootType == 1 && ("fixed_asset".equals(acctType) || "depreciation".equals(acctType))) {
                        // 固定资产/无形资产 → 投资活动
                        investingMap.merge(itemName, cashChange, BigDecimal::add);
                    } else if (rootType == 2 && ("2001".equals(counterAccount.getAccountCode().substring(0, 4))
                            || "2501".equals(counterAccount.getAccountCode().substring(0, 4))
                            || "2502".equals(counterAccount.getAccountCode().substring(0, 4)))) {
                        // 借款类 → 筹资活动
                        financingMap.merge(itemName, cashChange, BigDecimal::add);
                    } else if (rootType == 4) { // 权益类 → 筹资活动
                        financingMap.merge(itemName, cashChange, BigDecimal::add);
                    } else {
                        // 其他（应收、应付、存货等）→ 经营活动
                        operatingMap.merge(itemName, cashChange, BigDecimal::add);
                    }
                }
            }
        }

        // 4. 组装结果
        ErpCashFlowRespVO result = new ErpCashFlowRespVO();
        result.setOperatingItems(toItems(operatingMap));
        result.setInvestingItems(toItems(investingMap));
        result.setFinancingItems(toItems(financingMap));
        result.setNetOperating(operatingMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add));
        result.setNetInvesting(investingMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add));
        result.setNetFinancing(financingMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add));
        result.setNetCashFlow(result.getNetOperating().add(result.getNetInvesting()).add(result.getNetFinancing()));

        // 5. 计算期初/期末现金余额
        List<ErpGlEntryDO> allYearEntries = glEntryService.getEntriesByFiscalYear(fiscalYearId);
        BigDecimal openingCash = BigDecimal.ZERO;
        BigDecimal closingCash = BigDecimal.ZERO;
        for (ErpGlEntryDO e : allYearEntries) {
            if (!cashAccountIds.contains(e.getAccountId())) {
                continue;
            }
            BigDecimal d = e.getDebitAmount() != null ? e.getDebitAmount() : BigDecimal.ZERO;
            BigDecimal c = e.getCreditAmount() != null ? e.getCreditAmount() : BigDecimal.ZERO;
            BigDecimal net = d.subtract(c);
            if (startDate != null && e.getPostingDate().isBefore(startDate)) {
                openingCash = openingCash.add(net);
            }
            if (endDate == null || !e.getPostingDate().isAfter(endDate)) {
                closingCash = closingCash.add(net);
            }
        }
        result.setOpeningCash(openingCash);
        result.setClosingCash(closingCash);

        return result;
    }

    @Override
    public List<ErpAgingRespVO> getArAgingReport(LocalDate endDate) {
        return getAgingReport("receivable", endDate);
    }

    @Override
    public List<ErpAgingRespVO> getApAgingReport(LocalDate endDate) {
        return getAgingReport("payable", endDate);
    }

    // ========== 私有方法 ==========

    private List<ErpAgingRespVO> getAgingReport(String accountType, LocalDate endDate) {
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        // 1. 获取指定类型的叶子科目
        List<ErpChartOfAccountDO> accounts = chartOfAccountService.getLeafAccountsByType(accountType);
        if (CollUtil.isEmpty(accounts)) {
            return Collections.emptyList();
        }

        List<ErpAgingRespVO> result = new ArrayList<>();
        for (ErpChartOfAccountDO account : accounts) {
            // 2. 查询该科目所有分录
            List<ErpGlEntryDO> entries = glEntryService.getEntriesByAccountAndPeriod(account.getId(), null);
            // 过滤到截止日期
            final LocalDate end = endDate;
            entries = entries.stream().filter(e -> !e.getPostingDate().isAfter(end)).toList();

            if (entries.isEmpty()) {
                continue;
            }

            // 3. 按账龄分段
            BigDecimal current = BigDecimal.ZERO;
            BigDecimal days31to60 = BigDecimal.ZERO;
            BigDecimal days61to90 = BigDecimal.ZERO;
            BigDecimal over90 = BigDecimal.ZERO;
            BigDecimal total = BigDecimal.ZERO;

            for (ErpGlEntryDO entry : entries) {
                BigDecimal amount;
                if ("receivable".equals(accountType)) {
                    amount = (entry.getDebitAmount() != null ? entry.getDebitAmount() : BigDecimal.ZERO)
                            .subtract(entry.getCreditAmount() != null ? entry.getCreditAmount() : BigDecimal.ZERO);
                } else {
                    amount = (entry.getCreditAmount() != null ? entry.getCreditAmount() : BigDecimal.ZERO)
                            .subtract(entry.getDebitAmount() != null ? entry.getDebitAmount() : BigDecimal.ZERO);
                }
                long days = ChronoUnit.DAYS.between(entry.getPostingDate(), end);
                if (days <= 30) {
                    current = current.add(amount);
                } else if (days <= 60) {
                    days31to60 = days31to60.add(amount);
                } else if (days <= 90) {
                    days61to90 = days61to90.add(amount);
                } else {
                    over90 = over90.add(amount);
                }
                total = total.add(amount);
            }

            // 跳过余额为 0 的科目
            if (total.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }

            ErpAgingRespVO vo = new ErpAgingRespVO();
            vo.setAccountId(account.getId());
            vo.setAccountCode(account.getAccountCode());
            vo.setAccountName(account.getAccountName());
            vo.setTotal(total);
            vo.setCurrent(current);
            vo.setDays31to60(days31to60);
            vo.setDays61to90(days61to90);
            vo.setOver90(over90);
            result.add(vo);
        }

        result.sort(Comparator.comparing(ErpAgingRespVO::getAccountCode));
        return result;
    }

    private Map<Long, BigDecimal> sumByAccount(List<ErpGlEntryDO> entries, boolean isDebit) {
        Map<Long, BigDecimal> map = new HashMap<>();
        for (ErpGlEntryDO entry : entries) {
            BigDecimal amount = isDebit
                    ? (entry.getDebitAmount() != null ? entry.getDebitAmount() : BigDecimal.ZERO)
                    : (entry.getCreditAmount() != null ? entry.getCreditAmount() : BigDecimal.ZERO);
            map.merge(entry.getAccountId(), amount, BigDecimal::add);
        }
        return map;
    }

    private List<ErpCashFlowRespVO.Item> toItems(Map<String, BigDecimal> map) {
        return map.entrySet().stream()
                .filter(e -> e.getValue().compareTo(BigDecimal.ZERO) != 0)
                .map(e -> {
                    ErpCashFlowRespVO.Item item = new ErpCashFlowRespVO.Item();
                    item.setName(e.getKey());
                    item.setAmount(e.getValue());
                    return item;
                })
                .collect(Collectors.toList());
    }

    private ErpFiscalPeriodDO findFiscalPeriod(Long fiscalPeriodId) {
        ErpFiscalPeriodDO period = fiscalYearService.getFiscalPeriodListByYearId(null).stream()
                .filter(p -> p.getId().equals(fiscalPeriodId))
                .findFirst()
                .orElse(null);
        if (period == null) {
            List<cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalYearDO> years =
                    fiscalYearService.getFiscalYearSimpleList();
            for (var year : years) {
                List<ErpFiscalPeriodDO> periods = fiscalYearService.getFiscalPeriodListByYearId(year.getId());
                period = periods.stream().filter(p -> p.getId().equals(fiscalPeriodId)).findFirst().orElse(null);
                if (period != null) break;
            }
        }
        return period;
    }

}
