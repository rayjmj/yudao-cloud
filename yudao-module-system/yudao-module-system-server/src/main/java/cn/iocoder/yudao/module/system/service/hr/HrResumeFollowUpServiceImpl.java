package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeFollowUpDO;
import cn.iocoder.yudao.module.system.dal.mysql.hr.HrResumeFollowUpMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class HrResumeFollowUpServiceImpl implements HrResumeFollowUpService {

    @Resource
    private HrResumeFollowUpMapper followUpMapper;

    @Override
    public Long createFollowUp(Long resumeId, Integer type, String content, Integer oldStatus, Integer newStatus) {
        HrResumeFollowUpDO followUp = new HrResumeFollowUpDO();
        followUp.setResumeId(resumeId);
        followUp.setType(type);
        followUp.setContent(content);
        followUp.setOldStatus(oldStatus);
        followUp.setNewStatus(newStatus);
        followUpMapper.insert(followUp);
        return followUp.getId();
    }

    @Override
    public List<HrResumeFollowUpDO> getFollowUpListByResumeId(Long resumeId) {
        return followUpMapper.selectByResumeId(resumeId);
    }

}
