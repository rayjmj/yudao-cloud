package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import java.util.List;

public interface HrRecruitmentService {
    Long createDemand(HrRecruitmentDemandDO demand);
    void updateDemand(HrRecruitmentDemandDO demand);
    void deleteDemand(Long id);
    HrRecruitmentDemandDO getDemand(Long id);
    PageResult<HrRecruitmentDemandDO> getDemandPage(Integer pageNo, Integer pageSize, String positionName, Long deptId, Integer status);

    /**
     * 更新需求状态（BPM 回调使用）
     */
    void updateDemandStatus(Long id, Integer status);

    /**
     * 提交招聘需求送审
     */
    void submitDemand(Long id);

    Long createCandidate(HrCandidateDO candidate);
    void updateCandidate(HrCandidateDO candidate);
    void deleteCandidate(Long id);
    HrCandidateDO getCandidate(Long id);
    PageResult<HrCandidateDO> getCandidatePage(Integer pageNo, Integer pageSize, String name, Long demandId, Integer status);

    Long createInterview(HrInterviewDO interview);
    void updateInterview(HrInterviewDO interview);
    void deleteInterview(Long id);
    HrInterviewDO getInterview(Long id);
    List<HrInterviewDO> getInterviewListByCandidateId(Long candidateId);
}
