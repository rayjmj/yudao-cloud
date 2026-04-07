package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankAccountPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankAccountSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankAccountDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpBankAccountMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
public class ErpBankAccountServiceImpl implements ErpBankAccountService {

    @Resource
    private ErpBankAccountMapper bankAccountMapper;
    @Resource
    private ErpBankChannelService bankChannelService;
    @Resource
    private ErpAccountService accountService;

    @Override
    public Long createBankAccount(ErpBankAccountSaveReqVO createReqVO) {
        // 1. 校验关联
        accountService.validateAccount(createReqVO.getAccountId());
        bankChannelService.validateBankChannel(createReqVO.getChannelId());
        // 2. 校验银行账号唯一
        ErpBankAccountDO existing = bankAccountMapper.selectByBankAccountNo(createReqVO.getBankAccountNo());
        if (existing != null) {
            throw exception(BANK_ACCOUNT_NO_DUPLICATE, createReqVO.getBankAccountNo());
        }
        // 3. 插入
        ErpBankAccountDO bankAccount = BeanUtils.toBean(createReqVO, ErpBankAccountDO.class);
        if (bankAccount.getCurrency() == null) {
            bankAccount.setCurrency("CNY");
        }
        bankAccountMapper.insert(bankAccount);
        return bankAccount.getId();
    }

    @Override
    public void updateBankAccount(ErpBankAccountSaveReqVO updateReqVO) {
        // 1. 校验存在
        validateBankAccountExists(updateReqVO.getId());
        // 2. 校验关联
        accountService.validateAccount(updateReqVO.getAccountId());
        bankChannelService.validateBankChannel(updateReqVO.getChannelId());
        // 3. 校验银行账号唯一
        ErpBankAccountDO existing = bankAccountMapper.selectByBankAccountNo(updateReqVO.getBankAccountNo());
        if (existing != null && !existing.getId().equals(updateReqVO.getId())) {
            throw exception(BANK_ACCOUNT_NO_DUPLICATE, updateReqVO.getBankAccountNo());
        }
        // 4. 更新
        ErpBankAccountDO updateObj = BeanUtils.toBean(updateReqVO, ErpBankAccountDO.class);
        bankAccountMapper.updateById(updateObj);
    }

    @Override
    public void deleteBankAccount(Long id) {
        validateBankAccountExists(id);
        bankAccountMapper.deleteById(id);
    }

    private void validateBankAccountExists(Long id) {
        if (bankAccountMapper.selectById(id) == null) {
            throw exception(BANK_ACCOUNT_NOT_EXISTS);
        }
    }

    @Override
    public ErpBankAccountDO getBankAccount(Long id) {
        return bankAccountMapper.selectById(id);
    }

    @Override
    public ErpBankAccountDO validateBankAccount(Long id) {
        ErpBankAccountDO bankAccount = bankAccountMapper.selectById(id);
        if (bankAccount == null) {
            throw exception(BANK_ACCOUNT_NOT_EXISTS);
        }
        return bankAccount;
    }

    @Override
    public List<ErpBankAccountDO> getBankAccountListByStatus(Integer status) {
        return bankAccountMapper.selectListByStatus(status);
    }

    @Override
    public List<ErpBankAccountDO> getBankAccountListByChannelId(Long channelId) {
        return bankAccountMapper.selectListByChannelId(channelId);
    }

    @Override
    public ErpBankAccountDO getBankAccountByAccountId(Long accountId) {
        return bankAccountMapper.selectByAccountId(accountId);
    }

    @Override
    public PageResult<ErpBankAccountDO> getBankAccountPage(ErpBankAccountPageReqVO pageReqVO) {
        return bankAccountMapper.selectPage(pageReqVO);
    }

}
