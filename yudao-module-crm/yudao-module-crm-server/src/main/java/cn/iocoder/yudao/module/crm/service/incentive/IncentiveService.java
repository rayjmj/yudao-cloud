package cn.iocoder.yudao.module.crm.service.incentive;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.dal.dataobject.incentive.*;

public interface IncentiveService {

    Long createSalesTarget(IncentiveSalesTargetDO target);
    void updateSalesTarget(IncentiveSalesTargetDO target);
    void deleteSalesTarget(Long id);
    IncentiveSalesTargetDO getSalesTarget(Long id);
    PageResult<IncentiveSalesTargetDO> getSalesTargetPage(PageParam pageParam, Integer dimensionType, Integer periodType, String periodValue);

    Long createCommissionRule(IncentiveCommissionRuleDO rule);
    void updateCommissionRule(IncentiveCommissionRuleDO rule);
    void deleteCommissionRule(Long id);
    IncentiveCommissionRuleDO getCommissionRule(Long id);
    PageResult<IncentiveCommissionRuleDO> getCommissionRulePage(PageParam pageParam, String name, Integer status);

    Long createCommissionRecord(IncentiveCommissionRecordDO record);
    void updateCommissionRecord(IncentiveCommissionRecordDO record);
    void deleteCommissionRecord(Long id);
    IncentiveCommissionRecordDO getCommissionRecord(Long id);
    PageResult<IncentiveCommissionRecordDO> getCommissionRecordPage(PageParam pageParam, Long userId, String periodValue, Integer auditStatus);

    Long createRebatePolicy(IncentiveDealerRebatePolicyDO policy);
    void updateRebatePolicy(IncentiveDealerRebatePolicyDO policy);
    void deleteRebatePolicy(Long id);
    IncentiveDealerRebatePolicyDO getRebatePolicy(Long id);
    PageResult<IncentiveDealerRebatePolicyDO> getRebatePolicyPage(PageParam pageParam, String name, Integer rebateType, Integer status);

    Long createRebateRecord(IncentiveDealerRebateRecordDO record);
    void updateRebateRecord(IncentiveDealerRebateRecordDO record);
    void deleteRebateRecord(Long id);
    IncentiveDealerRebateRecordDO getRebateRecord(Long id);
    PageResult<IncentiveDealerRebateRecordDO> getRebateRecordPage(PageParam pageParam, Long dealerId, String periodValue, Integer auditStatus);

}
