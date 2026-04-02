package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice.ErpInvoicePageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice.ErpInvoiceSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpInvoiceDO;

import jakarta.validation.Valid;

public interface ErpInvoiceService {

    Long createInvoice(@Valid ErpInvoiceSaveReqVO createReqVO);

    void updateInvoice(@Valid ErpInvoiceSaveReqVO updateReqVO);

    void deleteInvoice(Long id);

    ErpInvoiceDO getInvoice(Long id);

    PageResult<ErpInvoiceDO> getInvoicePage(ErpInvoicePageReqVO pageReqVO);

    void verifyInvoice(Long id);

    void voidInvoice(Long id);
}
