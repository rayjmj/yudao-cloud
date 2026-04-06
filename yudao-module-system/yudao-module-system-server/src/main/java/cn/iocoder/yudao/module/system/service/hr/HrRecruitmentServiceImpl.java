package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import cn.iocoder.yudao.module.system.dal.mysql.hr.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import java.util.List;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
public class HrRecruitmentServiceImpl implements HrRecruitmentService {
    @Resource
    private HrRecruitmentDemandMapper demandMapper;
    @Resource
    private HrCandidateMapper candidateMapper;
    @Resource
    private HrInterviewMapper interviewMapper;

    @Override
    public Long createDemand(HrRecruitmentDemandDO demand) {
        demandMapper.insert(demand);
        return demand.getId();
    }

    @Override
    public void updateDemand(HrRecruitmentDemandDO demand) {
        if (demandMapper.selectById(demand.getId()) == null) throw exception(HR_RECRUITMENT_DEMAND_NOT_EXISTS);
        demandMapper.updateById(demand);
    }

    @Override
    public void deleteDemand(Long id) {
        if (demandMapper.selectById(id) == null) throw exception(HR_RECRUITMENT_DEMAND_NOT_EXISTS);
        demandMapper.deleteById(id);
    }

    @Override
    public HrRecruitmentDemandDO getDemand(Long id) {
        return demandMapper.selectById(id);
    }

    @Override
    public PageResult<HrRecruitmentDemandDO> getDemandPage(Integer pageNo, Integer pageSize, String positionName, Long deptId, Integer status) {
        return demandMapper.selectPage(pageNo, pageSize, positionName, deptId, status);
    }

    @Override
    public Long createCandidate(HrCandidateDO candidate) {
        candidateMapper.insert(candidate);
        return candidate.getId();
    }

    @Override
    public void updateCandidate(HrCandidateDO candidate) {
        if (candidateMapper.selectById(candidate.getId()) == null) throw exception(HR_CANDIDATE_NOT_EXISTS);
        candidateMapper.updateById(candidate);
    }

    @Override
    public void deleteCandidate(Long id) {
        if (candidateMapper.selectById(id) == null) throw exception(HR_CANDIDATE_NOT_EXISTS);
        candidateMapper.deleteById(id);
    }

    @Override
    public HrCandidateDO getCandidate(Long id) {
        return candidateMapper.selectById(id);
    }

    @Override
    public PageResult<HrCandidateDO> getCandidatePage(Integer pageNo, Integer pageSize, String name, Long demandId, Integer status) {
        return candidateMapper.selectPage(pageNo, pageSize, name, demandId, status);
    }

    @Override
    public Long createInterview(HrInterviewDO interview) {
        interviewMapper.insert(interview);
        return interview.getId();
    }

    @Override
    public void updateInterview(HrInterviewDO interview) {
        interviewMapper.updateById(interview);
    }

    @Override
    public void deleteInterview(Long id) {
        interviewMapper.deleteById(id);
    }

    @Override
    public HrInterviewDO getInterview(Long id) {
        return interviewMapper.selectById(id);
    }

    @Override
    public List<HrInterviewDO> getInterviewListByCandidateId(Long candidateId) {
        return interviewMapper.selectListByCandidateId(candidateId);
    }

    @Override
    public void updateDemandStatus(Long id, Integer status) {
        HrRecruitmentDemandDO demand = demandMapper.selectById(id);
        if (demand == null) {
            throw exception(HR_RECRUITMENT_DEMAND_NOT_EXISTS);
        }
        demandMapper.updateById(HrRecruitmentDemandDO.builder().id(id).status(status).build());
    }
}
