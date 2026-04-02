package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice.ErpInvoiceApplyPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice.ErpInvoiceApplySaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpInvoiceApplyDO;

import jakarta.validation.Valid;

public interface ErpInvoiceApplyService {

    Long createApply(@Valid ErpInvoiceApplySaveReqVO createReqVO);

    void updateApply(@Valid ErpInvoiceApplySaveReqVO updateReqVO);

    void deleteApply(Long id);

    ErpInvoiceApplyDO getApply(Long id);

    PageResult<ErpInvoiceApplyDO> getApplyPage(ErpInvoiceApplyPageReqVO pageReqVO);

    void auditApply(Long id, Boolean approved);
}
