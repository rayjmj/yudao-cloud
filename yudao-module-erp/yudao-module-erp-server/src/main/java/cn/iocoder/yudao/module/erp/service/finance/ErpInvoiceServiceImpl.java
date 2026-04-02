package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice.ErpInvoicePageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice.ErpInvoiceSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpInvoiceDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpInvoiceMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.INVOICE_NOT_EXISTS;

@Service
@Validated
public class ErpInvoiceServiceImpl implements ErpInvoiceService {

    @Resource
    private ErpInvoiceMapper invoiceMapper;
    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Override
    public Long createInvoice(ErpInvoiceSaveReqVO createReqVO) {
        ErpInvoiceDO invoice = ErpInvoiceDO.builder()
                .invoiceNo(noRedisDAO.generate(ErpNoRedisDAO.INVOICE_NO_PREFIX))
                .invoiceType(createReqVO.getInvoiceType())
                .invoiceCode(createReqVO.getInvoiceCode())
                .invoiceNumber(createReqVO.getInvoiceNumber())
                .invoiceDate(createReqVO.getInvoiceDate())
                .buyerName(createReqVO.getBuyerName())
                .buyerTaxNo(createReqVO.getBuyerTaxNo())
                .sellerName(createReqVO.getSellerName())
                .sellerTaxNo(createReqVO.getSellerTaxNo())
                .totalAmount(createReqVO.getTotalAmount())
                .taxExclusiveAmount(createReqVO.getTaxExclusiveAmount())
                .taxAmount(createReqVO.getTaxAmount())
                .taxRate(createReqVO.getTaxRate())
                .bizId(createReqVO.getBizId())
                .bizType(createReqVO.getBizType())
                .fileUrl(createReqVO.getFileUrl())
                .remark(createReqVO.getRemark())
                .status(0)
                .build();
        invoiceMapper.insert(invoice);
        return invoice.getId();
    }

    @Override
    public void updateInvoice(ErpInvoiceSaveReqVO updateReqVO) {
        validateInvoiceExists(updateReqVO.getId());
        ErpInvoiceDO updateObj = ErpInvoiceDO.builder()
                .id(updateReqVO.getId())
                .invoiceCode(updateReqVO.getInvoiceCode())
                .invoiceNumber(updateReqVO.getInvoiceNumber())
                .invoiceDate(updateReqVO.getInvoiceDate())
                .buyerName(updateReqVO.getBuyerName())
                .buyerTaxNo(updateReqVO.getBuyerTaxNo())
                .sellerName(updateReqVO.getSellerName())
                .sellerTaxNo(updateReqVO.getSellerTaxNo())
                .totalAmount(updateReqVO.getTotalAmount())
                .taxExclusiveAmount(updateReqVO.getTaxExclusiveAmount())
                .taxAmount(updateReqVO.getTaxAmount())
                .taxRate(updateReqVO.getTaxRate())
                .fileUrl(updateReqVO.getFileUrl())
                .remark(updateReqVO.getRemark())
                .build();
        invoiceMapper.updateById(updateObj);
    }

    @Override
    public void deleteInvoice(Long id) {
        validateInvoiceExists(id);
        invoiceMapper.deleteById(id);
    }

    @Override
    public ErpInvoiceDO getInvoice(Long id) {
        return invoiceMapper.selectById(id);
    }

    @Override
    public PageResult<ErpInvoiceDO> getInvoicePage(ErpInvoicePageReqVO pageReqVO) {
        return invoiceMapper.selectPage(pageReqVO);
    }

    @Override
    public void verifyInvoice(Long id) {
        ErpInvoiceDO invoice = validateInvoiceExists(id);
        invoiceMapper.updateById(ErpInvoiceDO.builder()
                .id(id)
                .status(10)
                .verifyDate(LocalDateTime.now())
                .build());
    }

    @Override
    public void voidInvoice(Long id) {
        validateInvoiceExists(id);
        invoiceMapper.updateById(ErpInvoiceDO.builder()
                .id(id)
                .status(30)
                .build());
    }

    private ErpInvoiceDO validateInvoiceExists(Long id) {
        ErpInvoiceDO invoice = invoiceMapper.selectById(id);
        if (invoice == null) {
            throw exception(INVOICE_NOT_EXISTS);
        }
        return invoice;
    }
}
