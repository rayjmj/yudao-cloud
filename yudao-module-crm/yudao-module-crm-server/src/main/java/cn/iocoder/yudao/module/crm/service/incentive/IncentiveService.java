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

    /**
     * 更新提成发放审批状态（BPM 回调使用）
     *
     * @param id     提成记录ID
     * @param status BPM 流程状态
     */
    void updateCommissionPayoutStatus(Long id, Integer status);

    /**
     * 更新经销商返利审批状态（BPM 回调使用）
     *
     * @param id     返利记录ID
     * @param status BPM 流程状态
     */
    void updateRebateStatus(Long id, Integer status);

    /**
     * 回款审批通过后，自动计提销售提成
     *
     * @param ownerUserId 回款负责人（销售员）
     * @param receivableAmount 回款金额
     * @param receivableId 回款单ID（业务溯源）
     */
    void calculateCommissionForReceivable(Long ownerUserId, java.math.BigDecimal receivableAmount, Long receivableId);

}
