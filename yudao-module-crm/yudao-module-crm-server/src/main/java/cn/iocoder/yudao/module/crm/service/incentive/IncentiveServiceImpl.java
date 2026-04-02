package cn.iocoder.yudao.module.crm.service.incentive;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.*;
import cn.iocoder.yudao.module.crm.dal.mysql.incentive.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.*;

@Service
@Validated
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

}
