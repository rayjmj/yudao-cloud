package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankTransferPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankTransferSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankTransferDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankTransferItemDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * ERP 银行转账指令 Service 接口
 */
public interface ErpBankTransferService {

    Long createBankTransfer(@Valid ErpBankTransferSaveReqVO createReqVO);

    void updateBankTransfer(@Valid ErpBankTransferSaveReqVO updateReqVO);

    void deleteBankTransfer(Long id);

    /**
     * 提交转账指令到银行
     */
    void submitBankTransfer(Long id);

    /**
     * 刷新转账状态（从银行查询）
     */
    void refreshBankTransferStatus(Long id);

    ErpBankTransferDO getBankTransfer(Long id);

    PageResult<ErpBankTransferDO> getBankTransferPage(ErpBankTransferPageReqVO pageReqVO);

    List<ErpBankTransferItemDO> getBankTransferItemListByTransferId(Long transferId);

}
