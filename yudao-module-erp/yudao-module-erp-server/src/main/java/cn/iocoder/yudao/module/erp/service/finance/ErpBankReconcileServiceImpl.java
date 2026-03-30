package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankStatementDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinancePaymentDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceReceiptDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpBankStatementMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFinancePaymentMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFinanceReceiptMapper;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class ErpBankReconcileServiceImpl implements ErpBankReconcileService {

    @Resource
    private ErpBankStatementMapper bankStatementMapper;
    @Resource
    private ErpFinancePaymentMapper financePaymentMapper;
    @Resource
    private ErpFinanceReceiptMapper financeReceiptMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int autoReconcile(Long bankAccountId) {
        // 1. 查询所有未对账的流水
        List<ErpBankStatementDO> unmatched = bankStatementMapper.selectListByReconcileStatus(0);
        // 过滤到指定银行账户
        unmatched = unmatched.stream()
                .filter(s -> bankAccountId.equals(s.getBankAccountId()))
                .toList();

        int matchCount = 0;
        for (ErpBankStatementDO statement : unmatched) {
            boolean matched = false;
            if (statement.getDirection() == 2) {
                // 支出 → 尝试匹配付款单
                matched = tryMatchPayment(statement);
            } else if (statement.getDirection() == 1) {
                // 收入 → 尝试匹配收款单
                matched = tryMatchReceipt(statement);
            }
            if (matched) {
                matchCount++;
            }
        }
        log.info("[autoReconcile] 银行账户({}) 自动对账完成，匹配 {} 条", bankAccountId, matchCount);
        return matchCount;
    }

    /**
     * 尝试按金额匹配付款单
     */
    private boolean tryMatchPayment(ErpBankStatementDO statement) {
        // 简单匹配策略：查找金额相同且已审核的付款单
        // 实际生产中应增加更多匹配维度（对方户名、时间窗口等）
        List<ErpFinancePaymentDO> payments = financePaymentMapper.selectList();
        for (ErpFinancePaymentDO payment : payments) {
            if (!ErpAuditStatus.APPROVE.getStatus().equals(payment.getStatus())) {
                continue;
            }
            if (payment.getPaymentPrice() != null
                    && payment.getPaymentPrice().compareTo(statement.getAmount()) == 0) {
                // 匹配成功
                updateReconcileStatus(statement, "payment", payment.getId());
                return true;
            }
        }
        return false;
    }

    /**
     * 尝试按金额匹配收款单
     */
    private boolean tryMatchReceipt(ErpBankStatementDO statement) {
        List<ErpFinanceReceiptDO> receipts = financeReceiptMapper.selectList();
        for (ErpFinanceReceiptDO receipt : receipts) {
            if (!ErpAuditStatus.APPROVE.getStatus().equals(receipt.getStatus())) {
                continue;
            }
            if (receipt.getReceiptPrice() != null
                    && receipt.getReceiptPrice().compareTo(statement.getAmount()) == 0) {
                updateReconcileStatus(statement, "receipt", receipt.getId());
                return true;
            }
        }
        return false;
    }

    private void updateReconcileStatus(ErpBankStatementDO statement, String voucherType, Long voucherId) {
        ErpBankStatementDO updateObj = new ErpBankStatementDO();
        updateObj.setId(statement.getId());
        updateObj.setReconcileStatus(1); // 已对账
        updateObj.setReconcileVoucherType(voucherType);
        updateObj.setReconcileVoucherId(voucherId);
        updateObj.setReconcileTime(LocalDateTime.now());
        bankStatementMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualReconcile(Long statementId, String voucherType, Long voucherId) {
        ErpBankStatementDO statement = bankStatementMapper.selectById(statementId);
        if (statement == null) {
            throw exception(BANK_STATEMENT_NOT_EXISTS);
        }
        if (statement.getReconcileStatus() == 1) {
            throw exception(BANK_RECONCILE_ALREADY_MATCHED);
        }
        // 校验金额匹配
        BigDecimal voucherAmount = getVoucherAmount(voucherType, voucherId);
        if (voucherAmount != null && voucherAmount.compareTo(statement.getAmount()) != 0) {
            throw exception(BANK_RECONCILE_AMOUNT_MISMATCH, statement.getAmount(), voucherAmount);
        }
        updateReconcileStatus(statement, voucherType, voucherId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReconcile(Long statementId) {
        ErpBankStatementDO statement = bankStatementMapper.selectById(statementId);
        if (statement == null) {
            throw exception(BANK_STATEMENT_NOT_EXISTS);
        }
        ErpBankStatementDO updateObj = new ErpBankStatementDO();
        updateObj.setId(statementId);
        updateObj.setReconcileStatus(0); // 恢复未对账
        updateObj.setReconcileVoucherType(null);
        updateObj.setReconcileVoucherId(null);
        updateObj.setReconcileTime(null);
        bankStatementMapper.updateById(updateObj);
    }

    private BigDecimal getVoucherAmount(String voucherType, Long voucherId) {
        if ("payment".equals(voucherType)) {
            ErpFinancePaymentDO payment = financePaymentMapper.selectById(voucherId);
            return payment != null ? payment.getPaymentPrice() : null;
        } else if ("receipt".equals(voucherType)) {
            ErpFinanceReceiptDO receipt = financeReceiptMapper.selectById(voucherId);
            return receipt != null ? receipt.getReceiptPrice() : null;
        }
        return null;
    }

}
