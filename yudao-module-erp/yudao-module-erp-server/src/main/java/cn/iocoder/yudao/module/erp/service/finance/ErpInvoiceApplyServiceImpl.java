package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice.ErpInvoiceApplyPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.invoice.ErpInvoiceApplySaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpInvoiceApplyDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpInvoiceDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpInvoiceApplyMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpInvoiceMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.INVOICE_APPLY_NOT_EXISTS;

@Service
@Validated
@Slf4j
public class ErpInvoiceApplyServiceImpl implements ErpInvoiceApplyService {

    @Resource
    private ErpInvoiceApplyMapper applyMapper;
    @Resource
    private ErpInvoiceMapper invoiceMapper;
    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Override
    public Long createApply(ErpInvoiceApplySaveReqVO createReqVO) {
        ErpInvoiceApplyDO apply = ErpInvoiceApplyDO.builder()
                .applyNo(noRedisDAO.generate(ErpNoRedisDAO.INVOICE_APPLY_NO_PREFIX))
                .applyType(createReqVO.getApplyType())
                .orderId(createReqVO.getOrderId())
                .partnerId(createReqVO.getPartnerId())
                .applyAmount(createReqVO.getApplyAmount())
                .invoiceTitle(createReqVO.getInvoiceTitle())
                .taxNo(createReqVO.getTaxNo())
                .applyDate(LocalDateTime.now())
                .status(0)
                .remark(createReqVO.getRemark())
                .build();
        applyMapper.insert(apply);
        return apply.getId();
    }

    @Override
    public void updateApply(ErpInvoiceApplySaveReqVO updateReqVO) {
        validateApplyExists(updateReqVO.getId());
        ErpInvoiceApplyDO updateObj = ErpInvoiceApplyDO.builder()
                .id(updateReqVO.getId())
                .applyAmount(updateReqVO.getApplyAmount())
                .invoiceTitle(updateReqVO.getInvoiceTitle())
                .taxNo(updateReqVO.getTaxNo())
                .remark(updateReqVO.getRemark())
                .build();
        applyMapper.updateById(updateObj);
    }

    @Override
    public void deleteApply(Long id) {
        validateApplyExists(id);
        applyMapper.deleteById(id);
    }

    @Override
    public ErpInvoiceApplyDO getApply(Long id) {
        return applyMapper.selectById(id);
    }

    @Override
    public PageResult<ErpInvoiceApplyDO> getApplyPage(ErpInvoiceApplyPageReqVO pageReqVO) {
        return applyMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditApply(Long id, Boolean approved) {
        ErpInvoiceApplyDO apply = validateApplyExists(id);
        applyMapper.updateById(ErpInvoiceApplyDO.builder()
                .id(id)
                .status(approved ? 10 : 30)
                .auditTime(LocalDateTime.now())
                .build());
        // 审核通过：自动创建发票记录（状态=0 待认证），invoiceCode/invoiceNumber留空待财务补填
        if (approved) {
            // 申请类型 1-销售开票 → 发票类型 1-销售发票；2-采购索票 → 2-采购发票
            ErpInvoiceDO invoice = ErpInvoiceDO.builder()
                    .invoiceNo(noRedisDAO.generate(ErpNoRedisDAO.INVOICE_NO_PREFIX))
                    .invoiceType(apply.getApplyType())
                    .invoiceDate(LocalDateTime.now())
                    .buyerName(apply.getInvoiceTitle())
                    .buyerTaxNo(apply.getTaxNo())
                    .totalAmount(apply.getApplyAmount())
                    .bizId(apply.getOrderId())
                    .bizType(apply.getApplyType()) // 1-销售订单 2-采购订单
                    .status(0) // 待认证
                    .remark("由开票申请[" + apply.getApplyNo() + "]自动创建")
                    .build();
            invoiceMapper.insert(invoice);
            // 回写 invoiceId 到申请单
            applyMapper.updateById(ErpInvoiceApplyDO.builder()
                    .id(id)
                    .invoiceId(invoice.getId())
                    .status(20) // 已开票
                    .build());
            log.info("[auditApply] 开票申请[{}]审核通过，自动创建发票记录[id={}]", apply.getApplyNo(), invoice.getId());
        }
    }

    private ErpInvoiceApplyDO validateApplyExists(Long id) {
        ErpInvoiceApplyDO apply = applyMapper.selectById(id);
        if (apply == null) {
            throw exception(INVOICE_APPLY_NOT_EXISTS);
        }
        return apply;
    }
}
