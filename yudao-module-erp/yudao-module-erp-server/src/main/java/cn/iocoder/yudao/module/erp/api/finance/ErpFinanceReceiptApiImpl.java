package cn.iocoder.yudao.module.erp.api.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.api.finance.dto.ErpFinanceReceiptCreateReqDTO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceReceiptDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFinanceReceiptMapper;
import cn.iocoder.yudao.module.erp.enums.ErpAuditStatus;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinanceReceiptService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@Validated
@Slf4j
public class ErpFinanceReceiptApiImpl implements ErpFinanceReceiptApi {

    @Resource
    private ErpFinanceReceiptService financeReceiptService;
    @Resource
    private ErpFinanceReceiptMapper financeReceiptMapper;

    @Override
    public CommonResult<Long> createFinanceReceipt(ErpFinanceReceiptCreateReqDTO createReqDTO) {
        // 1. DTO → SaveReqVO
        ErpFinanceReceiptSaveReqVO saveReqVO = new ErpFinanceReceiptSaveReqVO();
        saveReqVO.setCustomerId(createReqDTO.getCustomerId());
        saveReqVO.setAccountId(createReqDTO.getAccountId());
        saveReqVO.setReceiptTime(createReqDTO.getReceiptTime() != null ? createReqDTO.getReceiptTime() : LocalDateTime.now());
        saveReqVO.setDiscountPrice(BigDecimal.ZERO);
        saveReqVO.setRemark(createReqDTO.getRemark());

        // 2. 转换收款明细
        List<ErpFinanceReceiptSaveReqVO.Item> items = new ArrayList<>();
        if (createReqDTO.getItems() != null && !createReqDTO.getItems().isEmpty()) {
            for (ErpFinanceReceiptCreateReqDTO.Item dtoItem : createReqDTO.getItems()) {
                ErpFinanceReceiptSaveReqVO.Item item = new ErpFinanceReceiptSaveReqVO.Item();
                // bizType: sale_order→20, sale_out→21 等；默认 sale_out
                item.setBizType(parseBizType(dtoItem.getBizType()));
                Long bizId = dtoItem.getBizId();
                item.setBizId(bizId != null ? bizId : 0L);
                if (bizId == null || bizId == 0L) {
                    log.warn("[createFinanceReceipt][CRM回款明细未传 bizId，将按0处理; bizType={}]", dtoItem.getBizType());
                }
                item.setReceiptedPrice(BigDecimal.ZERO);
                item.setReceiptPrice(dtoItem.getReceiptPrice() != null ? dtoItem.getReceiptPrice() : createReqDTO.getTotalPrice());
                item.setRemark(dtoItem.getRemark());
                items.add(item);
            }
        }
        // 如果没有明细，创建一条默认明细
        if (items.isEmpty()) {
            ErpFinanceReceiptSaveReqVO.Item item = new ErpFinanceReceiptSaveReqVO.Item();
            item.setBizType(21); // 默认销售出库
            item.setBizId(0L);
            item.setReceiptedPrice(BigDecimal.ZERO);
            item.setReceiptPrice(createReqDTO.getTotalPrice() != null ? createReqDTO.getTotalPrice() : BigDecimal.ZERO);
            item.setRemark("CRM回款自动创建");
            items.add(item);
        }
        saveReqVO.setItems(items);

        // 3. 创建收款单
        Long receiptId = financeReceiptService.createFinanceReceipt(saveReqVO);
        // 4. 回写 crmReceivableId 到收款单（用于审核通过后回调 CRM）
        if (createReqDTO.getCrmReceivableId() != null) {
            financeReceiptMapper.updateById(ErpFinanceReceiptDO.builder()
                    .id(receiptId)
                    .crmReceivableId(createReqDTO.getCrmReceivableId())
                    .build());
        }
        log.info("[createFinanceReceipt] CRM回款联动创建ERP收款单成功, receiptId={}, crmReceivableId={}",
                receiptId, createReqDTO.getCrmReceivableId());
        return success(receiptId);
    }

    @Override
    public CommonResult<Boolean> approveFinanceReceiptForCrm(Long receiptId) {
        financeReceiptService.updateFinanceReceiptStatus(receiptId, ErpAuditStatus.APPROVE.getStatus());
        return success(true);
    }

    private Integer parseBizType(String bizTypeStr) {
        if (bizTypeStr == null) {
            return 21; // 默认销售出库
        }
        return switch (bizTypeStr) {
            case "sale_order" -> 20;
            case "sale_out" -> 21;
            case "sale_return" -> 22;
            case "purchase_order" -> 10;
            default -> 21;
        };
    }

}
