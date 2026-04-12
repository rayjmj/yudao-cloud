package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrOnboardingSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrOnboardingDO;

public interface HrOnboardingService {

    /**
     * 创建入职审批
     */
    Long createOnboarding(HrOnboardingSaveReqVO createReqVO);

    /**
     * 提交入职审批（发起BPM流程）
     */
    void submitOnboarding(Long id);

    /**
     * 获得入职审批
     */
    HrOnboardingDO getOnboarding(Long id);

    /**
     * 获得入职审批分页
     */
    PageResult<HrOnboardingDO> getOnboardingPage(PageParam pageParam, String name, Integer status);

    /**
     * BPM回调：审批通过
     */
    void onBpmApproved(Long onboardingId);

    /**
     * BPM回调：审批驳回
     */
    void onBpmRejected(Long onboardingId);

    /**
     * 手动审批通过（未接入BPM时使用）
     */
    void approveOnboarding(Long id);

    /**
     * 手动审批驳回（未接入BPM时使用）
     */
    void rejectOnboarding(Long id, String reason);

}
