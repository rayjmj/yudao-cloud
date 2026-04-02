package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntrySaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalPeriodDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockRecordDO;
import cn.iocoder.yudao.module.erp.dal.mysql.stock.ErpStockRecordMapper;
import cn.iocoder.yudao.module.erp.enums.stock.ErpStockRecordBizTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ErpCostAccountingServiceImpl implements ErpCostAccountingService {

    @Resource
    private ErpStockRecordMapper stockRecordMapper;
    @Resource
    private ErpFiscalYearService fiscalYearService;
    @Resource
    private ErpJournalEntryService journalEntryService;
    @Resource
    private ErpChartOfAccountService chartOfAccountService;

    @Override
    public BigDecimal calculateWeightedAverageCost(Long productId, LocalDate endDate) {
        // 查询该产品的所有入库记录
        List<ErpStockRecordDO> records = stockRecordMapper.selectListByProductId(productId);
        if (records == null || records.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // 按截止日期过滤
        if (endDate != null) {
            records = records.stream()
                    .filter(r -> !r.getCreateTime().toLocalDate().isAfter(endDate))
                    .collect(Collectors.toList());
        }

        // 只取入库记录（数量为正）
        BigDecimal totalCost = BigDecimal.ZERO;
        BigDecimal totalQty = BigDecimal.ZERO;
        for (ErpStockRecordDO record : records) {
            if (record.getCount().compareTo(BigDecimal.ZERO) > 0 && record.getTotalPrice() != null) {
                totalCost = totalCost.add(record.getTotalPrice());
                totalQty = totalQty.add(record.getCount());
            }
        }

        if (totalQty.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return totalCost.divide(totalQty, 6, RoundingMode.HALF_UP);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long executeCostClosing(Long fiscalPeriodId) {
        ErpFiscalPeriodDO period = fiscalYearService.getFiscalPeriod(fiscalPeriodId);
        if (period == null) {
            throw new RuntimeException("会计期间不存在");
        }

        LocalDate startDate = period.getStartDate();
        LocalDate endDate = period.getEndDate();

        // 1. 查询本期所有出库记录（销售出库、销售退货取消等）
        List<ErpStockRecordDO> outRecords = stockRecordMapper.selectListByDateRange(
                startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX));
        // 过滤出库类型
        List<ErpStockRecordDO> saleOutRecords = outRecords.stream()
                .filter(r -> r.getCount().compareTo(BigDecimal.ZERO) < 0)
                .filter(r -> r.getBizType() != null && (
                        r.getBizType().equals(ErpStockRecordBizTypeEnum.SALE_OUT.getType()) ||
                        r.getBizType().equals(ErpStockRecordBizTypeEnum.OTHER_OUT.getType())
                ))
                .collect(Collectors.toList());

        if (saleOutRecords.isEmpty()) {
            log.info("[executeCostClosing][期间({})无出库记录，跳过结转]", fiscalPeriodId);
            return null;
        }

        // 2. 按产品分组，计算加权平均成本
        Map<Long, List<ErpStockRecordDO>> productRecordMap = saleOutRecords.stream()
                .collect(Collectors.groupingBy(ErpStockRecordDO::getProductId));

        BigDecimal totalCostAmount = BigDecimal.ZERO;
        for (Map.Entry<Long, List<ErpStockRecordDO>> entry : productRecordMap.entrySet()) {
            Long productId = entry.getKey();
            List<ErpStockRecordDO> records = entry.getValue();

            BigDecimal unitCost = calculateWeightedAverageCost(productId, endDate);
            for (ErpStockRecordDO record : records) {
                BigDecimal outQty = record.getCount().abs();
                BigDecimal costAmount = outQty.multiply(unitCost);
                totalCostAmount = totalCostAmount.add(costAmount);
            }
        }

        if (totalCostAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        // 3. 生成结转凭证：借-主营业务成本 贷-库存商品
        ErpJournalEntrySaveReqVO journalVO = new ErpJournalEntrySaveReqVO();
        journalVO.setRemark("月末成本结转-" + period.getName());
        journalVO.setPostingDate(endDate);
        journalVO.setVoucherType(1); // 记账凭证
        journalVO.setFiscalYearId(period.getFiscalYearId());
        journalVO.setFiscalPeriodId(period.getId());

        ErpJournalEntrySaveReqVO.Item debitItem = new ErpJournalEntrySaveReqVO.Item();
        debitItem.setAccountId(chartOfAccountService.getByAccountCode("6401").getId()); // 主营业务成本
        debitItem.setDebitAmount(totalCostAmount);
        debitItem.setCreditAmount(BigDecimal.ZERO);
        debitItem.setSummary("月末库存成本结转");

        ErpJournalEntrySaveReqVO.Item creditItem = new ErpJournalEntrySaveReqVO.Item();
        creditItem.setAccountId(chartOfAccountService.getByAccountCode("1405").getId()); // 库存商品
        creditItem.setDebitAmount(BigDecimal.ZERO);
        creditItem.setCreditAmount(totalCostAmount);
        creditItem.setSummary("月末库存成本结转");

        journalVO.setItems(List.of(debitItem, creditItem));

        Long journalId = journalEntryService.createJournalEntry(journalVO);
        log.info("[executeCostClosing][期间({})成本结转完成，金额={}，凭证ID={}]",
                fiscalPeriodId, totalCostAmount, journalId);
        return journalId;
    }

}
