package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntrySaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalPeriodDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpVoucherTemplateDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpVoucherTemplateMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ERP 凭证自动化 Service 实现类
 *
 * 业务单据审核通过后，根据凭证模板自动生成记账凭证
 */
@Service
@Validated
@Slf4j
public class ErpAutoVoucherServiceImpl implements ErpAutoVoucherService {

    @Resource
    private ErpVoucherTemplateMapper voucherTemplateMapper;
    @Resource
    private ErpJournalEntryService journalEntryService;
    @Resource
    private ErpFiscalYearService fiscalYearService;

    @Override
    public void createAutoVoucher(String bizType, String bizNo, Long bizId,
                                   BigDecimal amount, String summary) {
        // 1. 查找凭证模板
        ErpVoucherTemplateDO template = voucherTemplateMapper.selectByBizType(bizType);
        if (template == null || !Boolean.TRUE.equals(template.getEnabled())) {
            log.debug("[createAutoVoucher][bizType({}) 无可用凭证模板，跳过自动生成]", bizType);
            return;
        }

        // 2. 查找当前会计期间
        LocalDate today = LocalDate.now();
        ErpFiscalPeriodDO period = fiscalYearService.getFiscalPeriodByDate(today);
        if (period == null) {
            log.warn("[createAutoVoucher][无法找到日期({})对应的会计期间，跳过自动生成凭证]", today);
            return;
        }

        // 3. 构建记账凭证
        ErpJournalEntrySaveReqVO saveReqVO = new ErpJournalEntrySaveReqVO();
        saveReqVO.setVoucherType(template.getVoucherType());
        saveReqVO.setPostingDate(today);
        saveReqVO.setFiscalYearId(period.getFiscalYearId());
        saveReqVO.setFiscalPeriodId(period.getId());
        saveReqVO.setRemark("[自动] " + summary + " | 单号:" + bizNo);

        // 4. 构建分录明细（借方 + 贷方）
        List<ErpJournalEntrySaveReqVO.Item> items = new ArrayList<>();
        // 借方分录
        ErpJournalEntrySaveReqVO.Item debitItem = new ErpJournalEntrySaveReqVO.Item();
        debitItem.setAccountId(template.getDebitAccountId());
        debitItem.setDebitAmount(amount);
        debitItem.setCreditAmount(BigDecimal.ZERO);
        debitItem.setSummary(summary);
        debitItem.setSort(1);
        items.add(debitItem);
        // 贷方分录
        ErpJournalEntrySaveReqVO.Item creditItem = new ErpJournalEntrySaveReqVO.Item();
        creditItem.setAccountId(template.getCreditAccountId());
        creditItem.setDebitAmount(BigDecimal.ZERO);
        creditItem.setCreditAmount(amount);
        creditItem.setSummary(summary);
        creditItem.setSort(2);
        items.add(creditItem);

        saveReqVO.setItems(items);

        // 5. 创建记账凭证
        try {
            Long journalEntryId = journalEntryService.createJournalEntry(saveReqVO);
            log.info("[createAutoVoucher][bizType({}) bizNo({}) 自动生成凭证 ID({})]",
                    bizType, bizNo, journalEntryId);
        } catch (Exception e) {
            log.error("[createAutoVoucher][bizType({}) bizNo({}) 自动生成凭证失败]",
                    bizType, bizNo, e);
        }
    }

}
