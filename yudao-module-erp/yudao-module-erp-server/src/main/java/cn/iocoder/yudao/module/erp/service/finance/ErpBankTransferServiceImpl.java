package cn.iocoder.yudao.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankTransferSaveReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankTransferPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankAccountDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankChannelDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankTransferDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankTransferItemDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpChartOfAccountDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalPeriodDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpGlEntryDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpBankTransferItemMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpBankTransferMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFiscalPeriodMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import cn.iocoder.yudao.module.erp.service.finance.bank.adapter.*;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.getSumValue;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class ErpBankTransferServiceImpl implements ErpBankTransferService {

    @Resource
    private ErpBankTransferMapper bankTransferMapper;
    @Resource
    private ErpBankTransferItemMapper bankTransferItemMapper;
    @Resource
    private ErpNoRedisDAO noRedisDAO;
    @Resource
    private ErpBankChannelService bankChannelService;
    @Resource
    private ErpBankAccountService bankAccountService;
    @Resource
    private ErpBankChannelAdapterFactory adapterFactory;
    @Resource
    private ErpGlEntryService glEntryService;
    @Resource
    private ErpChartOfAccountService chartOfAccountService;
    @Resource
    private ErpFiscalPeriodMapper fiscalPeriodMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBankTransfer(ErpBankTransferSaveReqVO createReqVO) {
        // 1. 校验
        bankChannelService.validateBankChannel(createReqVO.getChannelId());
        bankAccountService.validateBankAccount(createReqVO.getBankAccountId());

        // 2. 生成编号
        String no = noRedisDAO.generate(ErpNoRedisDAO.BANK_TRANSFER_NO_PREFIX);
        if (bankTransferMapper.selectByNo(no) != null) {
            throw exception(BANK_TRANSFER_NO_EXISTS);
        }

        // 3. 构建主表
        List<ErpBankTransferItemDO> items = convertList(createReqVO.getItems(),
                o -> BeanUtils.toBean(o, ErpBankTransferItemDO.class, item -> item.setStatus(10)));
        ErpBankTransferDO transfer = BeanUtils.toBean(createReqVO, ErpBankTransferDO.class);
        transfer.setNo(no);
        transfer.setStatus(10); // 待提交
        transfer.setTotalAmount(getSumValue(items, ErpBankTransferItemDO::getAmount, BigDecimal::add, BigDecimal.ZERO));
        transfer.setTotalCount(items.size());
        bankTransferMapper.insert(transfer);

        // 4. 插入明细
        items.forEach(item -> item.setTransferId(transfer.getId()));
        bankTransferItemMapper.insertBatch(items);

        return transfer.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBankTransfer(ErpBankTransferSaveReqVO updateReqVO) {
        // 1. 校验
        ErpBankTransferDO transfer = validateBankTransferExists(updateReqVO.getId());
        if (transfer.getStatus() != 10) { // 只有待提交状态可修改
            throw exception(BANK_TRANSFER_STATUS_ERROR, transfer.getStatus());
        }

        // 2. 更新主表
        List<ErpBankTransferItemDO> items = convertList(updateReqVO.getItems(),
                o -> BeanUtils.toBean(o, ErpBankTransferItemDO.class, item -> item.setStatus(10)));
        ErpBankTransferDO updateObj = BeanUtils.toBean(updateReqVO, ErpBankTransferDO.class);
        updateObj.setTotalAmount(getSumValue(items, ErpBankTransferItemDO::getAmount, BigDecimal::add, BigDecimal.ZERO));
        updateObj.setTotalCount(items.size());
        bankTransferMapper.updateById(updateObj);

        // 3. 更新明细（先删后插）
        bankTransferItemMapper.deleteByTransferId(transfer.getId());
        items.forEach(item -> item.setTransferId(transfer.getId()));
        bankTransferItemMapper.insertBatch(items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBankTransfer(Long id) {
        ErpBankTransferDO transfer = validateBankTransferExists(id);
        if (transfer.getStatus() != 10) {
            throw exception(BANK_TRANSFER_STATUS_ERROR, transfer.getStatus());
        }
        bankTransferMapper.deleteById(id);
        bankTransferItemMapper.deleteByTransferId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitBankTransfer(Long id) {
        // 1. 校验
        ErpBankTransferDO transfer = validateBankTransferExists(id);
        if (transfer.getStatus() != 10) {
            throw exception(BANK_TRANSFER_STATUS_ERROR, transfer.getStatus());
        }
        List<ErpBankTransferItemDO> items = bankTransferItemMapper.selectListByTransferId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(BANK_TRANSFER_SUBMIT_FAIL, "转账明细为空");
        }

        // 2. 获取适配器
        ErpBankChannelDO channel = bankChannelService.getBankChannel(transfer.getChannelId());
        ErpBankAccountDO bankAccount = bankAccountService.getBankAccount(transfer.getBankAccountId());
        ErpBankChannelAdapter adapter = adapterFactory.getAdapterOrMock(channel.getBankCode());
        if (adapter == null) {
            throw exception(BANK_TRANSFER_SUBMIT_FAIL, "未找到银行适配器: " + channel.getBankCode());
        }

        // 3. 调用适配器提交
        BankTransferResult result;
        if (items.size() == 1) {
            BankTransferRequest request = new BankTransferRequest();
            request.setPayerAccountNo(bankAccount.getBankAccountNo());
            request.setPayerName(bankAccount.getBankAccountName());
            request.setPayeeAccountNo(items.get(0).getPayeeAccountNo());
            request.setPayeeName(items.get(0).getPayeeName());
            request.setPayeeBankName(items.get(0).getPayeeBankName());
            request.setPayeeBankCode(items.get(0).getPayeeBankCode());
            request.setAmount(items.get(0).getAmount());
            request.setCurrency(items.get(0).getCurrency());
            request.setPurpose(items.get(0).getPurpose());
            request.setMerchantId(channel.getMerchantId());
            request.setApiBaseUrl(channel.getApiBaseUrl());
            result = adapter.submitTransfer(request);
        } else {
            BankBatchTransferRequest batchReq = new BankBatchTransferRequest();
            batchReq.setPayerAccountNo(bankAccount.getBankAccountNo());
            batchReq.setPayerName(bankAccount.getBankAccountName());
            batchReq.setMerchantId(channel.getMerchantId());
            batchReq.setApiBaseUrl(channel.getApiBaseUrl());
            batchReq.setItems(convertList(items, item -> {
                BankTransferRequest req = new BankTransferRequest();
                req.setPayeeAccountNo(item.getPayeeAccountNo());
                req.setPayeeName(item.getPayeeName());
                req.setPayeeBankName(item.getPayeeBankName());
                req.setPayeeBankCode(item.getPayeeBankCode());
                req.setAmount(item.getAmount());
                req.setCurrency(item.getCurrency());
                req.setPurpose(item.getPurpose());
                return req;
            }));
            result = adapter.submitBatchTransfer(batchReq);
        }

        // 4. 更新状态
        if (result.isSuccess()) {
            ErpBankTransferDO updateObj = new ErpBankTransferDO();
            updateObj.setId(id);
            updateObj.setStatus(result.getStatus() != null ? result.getStatus() : 20);
            updateObj.setBankSerialNo(result.getBankSerialNo());
            updateObj.setSubmitTime(LocalDateTime.now());
            if (result.getStatus() != null && result.getStatus() == 40) {
                updateObj.setFinishTime(LocalDateTime.now());
                // 更新明细状态
                items.forEach(item -> {
                    item.setStatus(40);
                    bankTransferItemMapper.updateById(item);
                });
                // 转账成功 → 自动生成 GL Entry
                ErpBankTransferDO finalTransfer = bankTransferMapper.selectById(id);
                createTransferGlEntries(finalTransfer, bankAccount);
            }
            bankTransferMapper.updateById(updateObj);
        } else {
            ErpBankTransferDO updateObj = new ErpBankTransferDO();
            updateObj.setId(id);
            updateObj.setStatus(60); // 失败
            updateObj.setFailReason(result.getErrorMessage());
            updateObj.setSubmitTime(LocalDateTime.now());
            updateObj.setFinishTime(LocalDateTime.now());
            bankTransferMapper.updateById(updateObj);
            throw exception(BANK_TRANSFER_SUBMIT_FAIL, result.getErrorMessage());
        }
    }

    @Override
    public void refreshBankTransferStatus(Long id) {
        ErpBankTransferDO transfer = validateBankTransferExists(id);
        if (transfer.getStatus() != 20 && transfer.getStatus() != 30) {
            return; // 只有已提交/处理中状态才需要刷新
        }
        ErpBankChannelDO channel = bankChannelService.getBankChannel(transfer.getChannelId());
        ErpBankChannelAdapter adapter = adapterFactory.getAdapterOrMock(channel.getBankCode());
        if (adapter == null) {
            return;
        }
        BankTransferStatusResult statusResult = adapter.queryTransferStatus(transfer.getBankSerialNo());
        if (statusResult.isSuccess() && statusResult.getStatus() != null) {
            ErpBankTransferDO updateObj = new ErpBankTransferDO();
            updateObj.setId(id);
            updateObj.setStatus(statusResult.getStatus());
            if (statusResult.getStatus() >= 40) { // 终态
                updateObj.setFinishTime(LocalDateTime.now());
                updateObj.setFailReason(statusResult.getFailReason());
            }
            bankTransferMapper.updateById(updateObj);
            // 异步刷新发现转账成功 → 补录 GL Entry
            if (statusResult.getStatus() == 40) {
                ErpBankAccountDO bankAccount = bankAccountService.getBankAccount(transfer.getBankAccountId());
                createTransferGlEntries(transfer, bankAccount);
            }
        }
    }

    private ErpBankTransferDO validateBankTransferExists(Long id) {
        ErpBankTransferDO transfer = bankTransferMapper.selectById(id);
        if (transfer == null) {
            throw exception(BANK_TRANSFER_NOT_EXISTS);
        }
        return transfer;
    }

    @Override
    public ErpBankTransferDO getBankTransfer(Long id) {
        return bankTransferMapper.selectById(id);
    }

    @Override
    public PageResult<ErpBankTransferDO> getBankTransferPage(ErpBankTransferPageReqVO pageReqVO) {
        return bankTransferMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ErpBankTransferItemDO> getBankTransferItemListByTransferId(Long transferId) {
        return bankTransferItemMapper.selectListByTransferId(transferId);
    }

    /**
     * 转账成功时自动生成 GL Entry
     * 借方：应付账款(2202) — 减少负债
     * 贷方：银行存款(1002) — 减少资产
     * 如果银行账户绑定了具体会计科目(chartAccountId)，则使用该科目替代 1002
     */
    private void createTransferGlEntries(ErpBankTransferDO transfer, ErpBankAccountDO bankAccount) {
        // 1. 查找会计科目（降级处理：科目不存在则不生成）
        ErpChartOfAccountDO payableAccount = chartOfAccountService.getByAccountCode("2202"); // 应付账款
        ErpChartOfAccountDO bankDepositAccount;
        if (bankAccount.getChartAccountId() != null) {
            bankDepositAccount = chartOfAccountService.getChartOfAccount(bankAccount.getChartAccountId());
        } else {
            bankDepositAccount = chartOfAccountService.getByAccountCode("1002"); // 银行存款
        }
        if (payableAccount == null || bankDepositAccount == null) {
            log.warn("[createTransferGlEntries][转账({}) 科目未初始化，跳过 GL Entry 生成]", transfer.getNo());
            return;
        }
        // 2. 查找会计期间
        LocalDate postingDate = transfer.getSubmitTime() != null
                ? transfer.getSubmitTime().toLocalDate() : LocalDate.now();
        ErpFiscalPeriodDO period = fiscalPeriodMapper.selectByDate(postingDate);
        Long fiscalYearId = period != null ? period.getFiscalYearId() : null;
        Long fiscalPeriodId = period != null ? period.getId() : null;

        // 3. 构建分录
        BigDecimal amount = transfer.getTotalAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        List<ErpGlEntryDO> entries = new ArrayList<>();
        entries.add(ErpGlEntryDO.builder()
                .postingDate(postingDate)
                .accountId(payableAccount.getId())
                .debitAmount(amount).creditAmount(BigDecimal.ZERO)
                .voucherType("transfer").voucherId(transfer.getId()).voucherNo(transfer.getNo())
                .fiscalYearId(fiscalYearId).fiscalPeriodId(fiscalPeriodId)
                .remark("银行转账: " + transfer.getNo())
                .isReversed(false)
                .build());
        entries.add(ErpGlEntryDO.builder()
                .postingDate(postingDate)
                .accountId(bankDepositAccount.getId())
                .debitAmount(BigDecimal.ZERO).creditAmount(amount)
                .voucherType("transfer").voucherId(transfer.getId()).voucherNo(transfer.getNo())
                .fiscalYearId(fiscalYearId).fiscalPeriodId(fiscalPeriodId)
                .remark("银行转账: " + transfer.getNo())
                .isReversed(false)
                .build());
        glEntryService.createEntries(entries);
        log.info("[createTransferGlEntries][转账({}) GL Entry 已生成]", transfer.getNo());
    }

}
