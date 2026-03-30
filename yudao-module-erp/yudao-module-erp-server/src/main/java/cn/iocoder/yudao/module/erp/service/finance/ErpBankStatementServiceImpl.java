package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankStatementPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankAccountDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankChannelDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankStatementDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpBankStatementMapper;
import cn.iocoder.yudao.module.erp.service.finance.bank.adapter.*;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class ErpBankStatementServiceImpl implements ErpBankStatementService {

    @Resource
    private ErpBankStatementMapper bankStatementMapper;
    @Resource
    private ErpBankAccountService bankAccountService;
    @Resource
    private ErpBankChannelService bankChannelService;
    @Resource
    private ErpBankChannelAdapterFactory adapterFactory;

    @Override
    public int fetchAndSaveStatements(Long bankAccountId, LocalDate startDate, LocalDate endDate) {
        // 1. 获取银行账户和渠道信息
        ErpBankAccountDO bankAccount = bankAccountService.validateBankAccount(bankAccountId);
        ErpBankChannelDO channel = bankChannelService.getBankChannel(bankAccount.getChannelId());
        ErpBankChannelAdapter adapter = adapterFactory.getAdapterOrMock(channel.getBankCode());
        if (adapter == null) {
            log.warn("[fetchAndSaveStatements] 未找到银行适配器: {}", channel.getBankCode());
            return 0;
        }

        // 2. 构建查询参数
        BankAccountInfo accountInfo = new BankAccountInfo();
        accountInfo.setAccountNo(bankAccount.getBankAccountNo());
        accountInfo.setAccountName(bankAccount.getBankAccountName());
        accountInfo.setBankName(bankAccount.getBankName());
        accountInfo.setBankBranchCode(bankAccount.getBankBranchCode());
        accountInfo.setCurrency(bankAccount.getCurrency());
        accountInfo.setMerchantId(channel.getMerchantId());
        accountInfo.setApiBaseUrl(channel.getApiBaseUrl());

        // 3. 拉取流水
        List<BankStatementResult> results = adapter.queryStatements(accountInfo, startDate, endDate);
        int count = 0;
        for (BankStatementResult result : results) {
            // 去重：按流水号检查
            if (bankStatementMapper.selectByBankSerialNo(result.getBankSerialNo()) != null) {
                continue;
            }
            ErpBankStatementDO statement = ErpBankStatementDO.builder()
                    .bankAccountId(bankAccountId)
                    .transactionDate(result.getTransactionDate())
                    .transactionTime(result.getTransactionTime())
                    .bankSerialNo(result.getBankSerialNo())
                    .direction(result.getDirection())
                    .amount(result.getAmount())
                    .balanceAfter(result.getBalanceAfter())
                    .counterpartyName(result.getCounterpartyName())
                    .counterpartyAccount(result.getCounterpartyAccount())
                    .counterpartyBank(result.getCounterpartyBank())
                    .purpose(result.getPurpose())
                    .reconcileStatus(0) // 未对账
                    .build();
            bankStatementMapper.insert(statement);
            count++;
        }
        log.info("[fetchAndSaveStatements] 银行账户({}) 拉取流水 {} 条，新增 {} 条",
                bankAccount.getBankAccountNo(), results.size(), count);
        return count;
    }

    @Override
    public ErpBankStatementDO getBankStatement(Long id) {
        return bankStatementMapper.selectById(id);
    }

    @Override
    public PageResult<ErpBankStatementDO> getBankStatementPage(ErpBankStatementPageReqVO pageReqVO) {
        return bankStatementMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ErpBankStatementDO> getBankStatementListByAccountAndDate(Long bankAccountId,
                                                                         LocalDate startDate, LocalDate endDate) {
        return bankStatementMapper.selectListByBankAccountIdAndDateRange(bankAccountId, startDate, endDate);
    }

}
