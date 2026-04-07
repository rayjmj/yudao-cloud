package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankAccountPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankAccountSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankAccountDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * ERP 银行账户 Service 接口
 */
public interface ErpBankAccountService {

    Long createBankAccount(@Valid ErpBankAccountSaveReqVO createReqVO);

    void updateBankAccount(@Valid ErpBankAccountSaveReqVO updateReqVO);

    void deleteBankAccount(Long id);

    ErpBankAccountDO getBankAccount(Long id);

    ErpBankAccountDO validateBankAccount(Long id);

    List<ErpBankAccountDO> getBankAccountListByStatus(Integer status);

    List<ErpBankAccountDO> getBankAccountListByChannelId(Long channelId);

    ErpBankAccountDO getBankAccountByAccountId(Long accountId);

    /**
     * 分页查询银行账户
     */
    PageResult<ErpBankAccountDO> getBankAccountPage(ErpBankAccountPageReqVO pageReqVO);

}
