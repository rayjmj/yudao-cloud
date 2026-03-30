package cn.iocoder.yudao.module.erp.service.finance.bank.adapter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Mock 银企直连适配器
 *
 * 用于开发和测试环境，模拟银行 API 返回。
 */
@Component
@Slf4j
public class ErpBankChannelMockAdapter implements ErpBankChannelAdapter {

    @Override
    public BankBalanceResult queryBalance(BankAccountInfo account) {
        log.info("[queryBalance][Mock] 查询账户余额: {}", account.getAccountNo());
        BankBalanceResult result = new BankBalanceResult();
        result.setSuccess(true);
        result.setAvailableBalance(new BigDecimal("1000000.00"));
        result.setBookBalance(new BigDecimal("1050000.00"));
        result.setCurrency("CNY");
        return result;
    }

    @Override
    public List<BankStatementResult> queryStatements(BankAccountInfo account, LocalDate startDate, LocalDate endDate) {
        log.info("[queryStatements][Mock] 查询流水: {} ~ {}", startDate, endDate);
        List<BankStatementResult> results = new ArrayList<>();
        // 模拟生成 3 条流水
        BankStatementResult s1 = new BankStatementResult();
        s1.setBankSerialNo("MOCK" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        s1.setTransactionDate(startDate);
        s1.setTransactionTime(startDate.atTime(10, 30));
        s1.setDirection(1); // 收入
        s1.setAmount(new BigDecimal("50000.00"));
        s1.setBalanceAfter(new BigDecimal("1050000.00"));
        s1.setCounterpartyName("模拟客户A");
        s1.setCounterpartyAccount("6225881234567890");
        s1.setCounterpartyBank("工商银行");
        s1.setPurpose("货款");
        results.add(s1);

        BankStatementResult s2 = new BankStatementResult();
        s2.setBankSerialNo("MOCK" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        s2.setTransactionDate(startDate.plusDays(1));
        s2.setTransactionTime(startDate.plusDays(1).atTime(14, 15));
        s2.setDirection(2); // 支出
        s2.setAmount(new BigDecimal("20000.00"));
        s2.setBalanceAfter(new BigDecimal("1030000.00"));
        s2.setCounterpartyName("模拟供应商B");
        s2.setCounterpartyAccount("6225889876543210");
        s2.setCounterpartyBank("建设银行");
        s2.setPurpose("采购款");
        results.add(s2);

        return results;
    }

    @Override
    public BankTransferResult submitTransfer(BankTransferRequest request) {
        log.info("[submitTransfer][Mock] 单笔转账: {} -> {} 金额: {}",
                request.getPayerAccountNo(), request.getPayeeAccountNo(), request.getAmount());
        BankTransferResult result = new BankTransferResult();
        result.setSuccess(true);
        result.setBankSerialNo("MOCK" + System.currentTimeMillis());
        result.setStatus(40); // 直接成功
        return result;
    }

    @Override
    public BankTransferResult submitBatchTransfer(BankBatchTransferRequest request) {
        log.info("[submitBatchTransfer][Mock] 批量转账: {} 笔",
                request.getItems() != null ? request.getItems().size() : 0);
        BankTransferResult result = new BankTransferResult();
        result.setSuccess(true);
        result.setBankSerialNo("MOCKBATCH" + System.currentTimeMillis());
        result.setStatus(40); // 直接成功
        return result;
    }

    @Override
    public BankTransferStatusResult queryTransferStatus(String bankSerialNo) {
        log.info("[queryTransferStatus][Mock] 查询转账状态: {}", bankSerialNo);
        BankTransferStatusResult result = new BankTransferStatusResult();
        result.setSuccess(true);
        result.setStatus(40); // 成功
        return result;
    }

    @Override
    public byte[] downloadReceipt(String bankSerialNo) {
        log.info("[downloadReceipt][Mock] 下载回单: {}", bankSerialNo);
        return ("Mock 电子回单 - 流水号: " + bankSerialNo).getBytes();
    }

    @Override
    public String getBankCode() {
        return "MOCK";
    }

}
