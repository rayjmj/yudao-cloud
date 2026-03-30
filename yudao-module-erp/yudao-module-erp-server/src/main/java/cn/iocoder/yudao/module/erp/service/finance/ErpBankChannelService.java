package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankChannelPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankChannelSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankChannelDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * ERP 银行渠道 Service 接口
 */
public interface ErpBankChannelService {

    Long createBankChannel(@Valid ErpBankChannelSaveReqVO createReqVO);

    void updateBankChannel(@Valid ErpBankChannelSaveReqVO updateReqVO);

    void deleteBankChannel(Long id);

    ErpBankChannelDO getBankChannel(Long id);

    ErpBankChannelDO validateBankChannel(Long id);

    PageResult<ErpBankChannelDO> getBankChannelPage(ErpBankChannelPageReqVO pageReqVO);

    List<ErpBankChannelDO> getBankChannelListByStatus(Integer status);

}
