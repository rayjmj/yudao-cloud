package cn.iocoder.yudao.module.crm.service.incentive;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.*;
import cn.iocoder.yudao.module.crm.dal.mysql.incentive.*;
import cn.iocoder.yudao.module.erp.api.finance.ErpOaFinanceApi;
import cn.iocoder.yudao.module.erp.api.finance.dto.ErpIntegratedJournalCreateReqDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class IncentiveServiceImpl implements IncentiveService {

    @Resource
    private IncentiveSalesTargetMapper salesTargetMapper;
    @Resource
    private IncentiveCommissionRuleMapper commissionRuleMapper;
    @Resource
    private IncentiveCommissionRecordMapper commissionRecordMapper;
    @Resource
    private IncentiveDealerRebatePolicyMapper rebatePolicyMapper;
    @Resource
    private IncentiveDealerRebateRecordMapper rebateRecordMapper;
    @Resource
    private ErpOaFinanceApi erpOaFinanceApi;

    // ===== 销售目标 =====
    @Override
    public Long createSalesTarget(IncentiveSalesTargetDO target) {
        salesTargetMapper.insert(target);
        return target.getId();
    }

    @Override
    public void updateSalesTarget(IncentiveSalesTargetDO target) {
        if (salesTargetMapper.selectById(target.getId()) == null) throw exception(SALES_TARGET_NOT_EXISTS);
        salesTargetMapper.updateById(target);
    }

    @Override
    public void deleteSalesTarget(Long id) {
        if (salesTargetMapper.selectById(id) == null) throw exception(SALES_TARGET_NOT_EXISTS);
        salesTargetMapper.deleteById(id);
    }

    @Override
    public IncentiveSalesTargetDO getSalesTarget(Long id) { return salesTargetMapper.selectById(id); }

    @Override
    public PageResult<IncentiveSalesTargetDO> getSalesTargetPage(PageParam pageParam, Integer dimensionType, Integer periodType, String periodValue) {
        return salesTargetMapper.selectPage(pageParam, dimensionType, periodType, periodValue);
    }

    // ===== 提成规则 =====
    @Override
    public Long createCommissionRule(IncentiveCommissionRuleDO rule) {
        commissionRuleMapper.insert(rule);
        return rule.getId();
    }

    @Override
    public void updateCommissionRule(IncentiveCommissionRuleDO rule) {
        if (commissionRuleMapper.selectById(rule.getId()) == null) throw exception(COMMISSION_RULE_NOT_EXISTS);
        commissionRuleMapper.updateById(rule);
    }

    @Override
    public void deleteCommissionRule(Long id) {
        if (commissionRuleMapper.selectById(id) == null) throw exception(COMMISSION_RULE_NOT_EXISTS);
        commissionRuleMapper.deleteById(id);
    }

    @Override
    public IncentiveCommissionRuleDO getCommissionRule(Long id) { return commissionRuleMapper.selectById(id); }

    @Override
    public PageResult<IncentiveCommissionRuleDO> getCommissionRulePage(PageParam pageParam, String name, Integer status) {
        return commissionRuleMapper.selectPage(pageParam, name, status);
    }

    // ===== 提成明细 =====
    @Override
    public Long createCommissionRecord(IncentiveCommissionRecordDO record) {
        commissionRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    public void updateCommissionRecord(IncentiveCommissionRecordDO record) {
        if (commissionRecordMapper.selectById(record.getId()) == null) throw exception(COMMISSION_RECORD_NOT_EXISTS);
        commissionRecordMapper.updateById(record);
    }

    @Override
    public void deleteCommissionRecord(Long id) {
        if (commissionRecordMapper.selectById(id) == null) throw exception(COMMISSION_RECORD_NOT_EXISTS);
        commissionRecordMapper.deleteById(id);
    }

    @Override
    public IncentiveCommissionRecordDO getCommissionRecord(Long id) { return commissionRecordMapper.selectById(id); }

    @Override
    public PageResult<IncentiveCommissionRecordDO> getCommissionRecordPage(PageParam pageParam, Long userId, String periodValue, Integer auditStatus) {
        return commissionRecordMapper.selectPage(pageParam, userId, periodValue, auditStatus);
    }

    // ===== 返利政策 =====
    @Override
    public Long createRebatePolicy(IncentiveDealerRebatePolicyDO policy) {
        rebatePolicyMapper.insert(policy);
        return policy.getId();
    }

    @Override
    public void updateRebatePolicy(IncentiveDealerRebatePolicyDO policy) {
        if (rebatePolicyMapper.selectById(policy.getId()) == null) throw exception(REBATE_POLICY_NOT_EXISTS);
        rebatePolicyMapper.updateById(policy);
    }

    @Override
    public void deleteRebatePolicy(Long id) {
        if (rebatePolicyMapper.selectById(id) == null) throw exception(REBATE_POLICY_NOT_EXISTS);
        rebatePolicyMapper.deleteById(id);
    }

    @Override
    public IncentiveDealerRebatePolicyDO getRebatePolicy(Long id) { return rebatePolicyMapper.selectById(id); }

    @Override
    public PageResult<IncentiveDealerRebatePolicyDO> getRebatePolicyPage(PageParam pageParam, String name, Integer rebateType, Integer status) {
        return rebatePolicyMapper.selectPage(pageParam, name, rebateType, status);
    }

    // ===== 返利核算 =====
    @Override
    public Long createRebateRecord(IncentiveDealerRebateRecordDO record) {
        rebateRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    public void updateRebateRecord(IncentiveDealerRebateRecordDO record) {
        if (rebateRecordMapper.selectById(record.getId()) == null) throw exception(REBATE_RECORD_NOT_EXISTS);
        rebateRecordMapper.updateById(record);
    }

    @Override
    public void deleteRebateRecord(Long id) {
        if (rebateRecordMapper.selectById(id) == null) throw exception(REBATE_RECORD_NOT_EXISTS);
        rebateRecordMapper.deleteById(id);
    }

    @Override
    public IncentiveDealerRebateRecordDO getRebateRecord(Long id) { return rebateRecordMapper.selectById(id); }

    @Override
    public PageResult<IncentiveDealerRebateRecordDO> getRebateRecordPage(PageParam pageParam, Long dealerId, String periodValue, Integer auditStatus) {
        return rebateRecordMapper.selectPage(pageParam, dealerId, periodValue, auditStatus);
    }

    @Override
    public void updateCommissionPayoutStatus(Long id, Integer status) {
        IncentiveCommissionRecordDO record = commissionRecordMapper.selectById(id);
        if (record == null) {
            throw exception(COMMISSION_RECORD_NOT_EXISTS);
        }
        IncentiveCommissionRecordDO updateObj = new IncentiveCommissionRecordDO();
        updateObj.setId(id);
        updateObj.setAuditStatus(status);
        commissionRecordMapper.updateById(updateObj);

        // 审核通过(status=1)且未生成过凭证时，生成 ERP 费用凭证
        if (Integer.valueOf(1).equals(status) && record.getPaymentId() == null) {
            postCommissionJournalIfPossible(record);
        }
    }

    /**
     * 提成审核通过后生成 ERP 费用凭证
     */
    private void postCommissionJournalIfPossible(IncentiveCommissionRecordDO record) {
        BigDecimal amount = record.getCommissionAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("[postCommissionJournalIfPossible][recordId({}) 提成金额无效，跳过 ERP 凭证]", record.getId());
            return;
        }
        try {
            ErpIntegratedJournalCreateReqDTO dto = new ErpIntegratedJournalCreateReqDTO();
            dto.setSourceType("CRM_COMMISSION");
            dto.setSourceId(record.getId());
            // 按提成期间解析记账日期
            LocalDate postingDate = LocalDate.now();
            if (record.getPeriodValue() != null) {
                try {
                    YearMonth ym = YearMonth.parse(record.getPeriodValue(), DateTimeFormatter.ofPattern("yyyy-MM"));
                    postingDate = ym.atEndOfMonth();
                } catch (Exception ignored) {}
            }
            dto.setPostingDate(postingDate);
            dto.setAmount(amount);
            dto.setRemark("销售提成-" + record.getPeriodValue() + "-userId:" + record.getUserId());
            Long journalId = erpOaFinanceApi.createIntegratedJournal(dto).getCheckedData();
            // 回写凭证ID到提成记录
            IncentiveCommissionRecordDO update = new IncentiveCommissionRecordDO();
            update.setId(record.getId());
            update.setPaymentId(journalId);
            commissionRecordMapper.updateById(update);
            log.info("[postCommissionJournalIfPossible][recordId({}) 成功生成 ERP 凭证 journalId={}]", record.getId(), journalId);
        } catch (Exception e) {
            log.error("[postCommissionJournalIfPossible][recordId({}) 生成 ERP 凭证失败]", record.getId(), e);
        }
    }

    @Override
    public void updateRebateStatus(Long id, Integer status) {
        IncentiveDealerRebateRecordDO record = rebateRecordMapper.selectById(id);
        if (record == null) {
            throw exception(REBATE_RECORD_NOT_EXISTS);
        }
        IncentiveDealerRebateRecordDO updateObj = new IncentiveDealerRebateRecordDO();
        updateObj.setId(id);
        updateObj.setAuditStatus(status);
        rebateRecordMapper.updateById(updateObj);

        // 审核通过(status=1)时，生成 ERP 费用凭证
        if (Integer.valueOf(1).equals(status)) {
            postRebateJournalIfPossible(record);
        }
    }

    /**
     * 返利审核通过后生成 ERP 费用凭证
     */
    private void postRebateJournalIfPossible(IncentiveDealerRebateRecordDO record) {
        BigDecimal amount = record.getRebateAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("[postRebateJournalIfPossible][recordId({}) 返利金额无效，跳过 ERP 凭证]", record.getId());
            return;
        }
        try {
            ErpIntegratedJournalCreateReqDTO dto = new ErpIntegratedJournalCreateReqDTO();
            dto.setSourceType("CRM_DEALER_REBATE");
            dto.setSourceId(record.getId());
            LocalDate postingDate = LocalDate.now();
            if (record.getPeriodValue() != null) {
                try {
                    YearMonth ym = YearMonth.parse(record.getPeriodValue(), DateTimeFormatter.ofPattern("yyyy-MM"));
                    postingDate = ym.atEndOfMonth();
                } catch (Exception ignored) {}
            }
            dto.setPostingDate(postingDate);
            dto.setAmount(amount);
            dto.setRemark("经销商返利-" + record.getPeriodValue() + "-dealerId:" + record.getDealerId());
            Long journalId = erpOaFinanceApi.createIntegratedJournal(dto).getCheckedData();
            log.info("[postRebateJournalIfPossible][recordId({}) 成功生成 ERP 凭证 journalId={}]", record.getId(), journalId);
        } catch (Exception e) {
            log.error("[postRebateJournalIfPossible][recordId({}) 生成 ERP 凭证失败]", record.getId(), e);
        }
    }

    // ===== 回款→自动计提 =====

    @Override
    public void calculateCommissionForReceivable(Long ownerUserId, BigDecimal receivableAmount, Long receivableId) {
        if (ownerUserId == null || receivableAmount == null || receivableAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        LocalDate today = LocalDate.now();
        // 查找按回款(baseType=1)生效的提成规则
        List<IncentiveCommissionRuleDO> rules = commissionRuleMapper.selectActiveByBaseType(1, today);
        if (rules.isEmpty()) {
            log.info("[calculateCommissionForReceivable][receivableId({}) 无生效提成规则，跳过]", receivableId);
            return;
        }
        // 取第一条匹配规则（后续可扩展为按岗位匹配）
        IncentiveCommissionRuleDO rule = rules.get(0);
        BigDecimal rate = resolveCommissionRate(rule.getLadderRules(), receivableAmount);
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            log.info("[calculateCommissionForReceivable][receivableId({}) 提成比例为0，跳过]", receivableId);
            return;
        }
        BigDecimal commissionAmount = receivableAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        String periodValue = YearMonth.from(today).format(DateTimeFormatter.ofPattern("yyyy-MM"));

        IncentiveCommissionRecordDO record = new IncentiveCommissionRecordDO();
        record.setUserId(ownerUserId);
        record.setPeriodValue(periodValue);
        record.setRuleId(rule.getId());
        record.setBaseAmount(receivableAmount);
        record.setCommissionAmount(commissionAmount);
        record.setAuditStatus(0); // 待审核
        commissionRecordMapper.insert(record);
        log.info("[calculateCommissionForReceivable][receivableId({}) 自动计提: userId={}, amount={}, commission={}]",
                receivableId, ownerUserId, receivableAmount, commissionAmount);
    }

    /**
     * 解析阶梯规则JSON，返回匹配的提成比例
     * ladderRules 格式示例: [{"min":0,"max":100000,"rate":0.03},{"min":100000,"max":500000,"rate":0.05}]
     */
    private BigDecimal resolveCommissionRate(String ladderRules, BigDecimal amount) {
        if (ladderRules == null || ladderRules.isBlank()) {
            return null;
        }
        try {
            JSONArray arr = JSONUtil.parseArray(ladderRules);
            for (int i = 0; i < arr.size(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                BigDecimal min = obj.getBigDecimal("min");
                BigDecimal max = obj.getBigDecimal("max");
                BigDecimal rate = obj.getBigDecimal("rate");
                if (min == null) min = BigDecimal.ZERO;
                boolean aboveMin = amount.compareTo(min) >= 0;
                boolean belowMax = max == null || amount.compareTo(max) < 0;
                if (aboveMin && belowMax) {
                    return rate;
                }
            }
            // 超过所有阶梯，取最后一档
            if (!arr.isEmpty()) {
                return arr.getJSONObject(arr.size() - 1).getBigDecimal("rate");
            }
        } catch (Exception e) {
            log.error("[resolveCommissionRate][解析阶梯规则失败: {}]", ladderRules, e);
        }
        return null;
    }

}
