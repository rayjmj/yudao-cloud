package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrInterviewRecordSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrInterviewRecordDO;
import cn.iocoder.yudao.module.system.dal.mysql.hr.HrInterviewRecordMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.HR_INTERVIEW_RECORD_NOT_EXISTS;

@Service
@Validated
public class HrInterviewRecordServiceImpl implements HrInterviewRecordService {

    @Resource
    private HrInterviewRecordMapper interviewRecordMapper;
    @Resource
    private HrResumeFollowUpService followUpService;

    @Override
    public Long createInterviewRecord(HrInterviewRecordSaveReqVO createReqVO) {
        HrInterviewRecordDO record = BeanUtils.toBean(createReqVO, HrInterviewRecordDO.class);
        // 自动计算轮次
        if (record.getRound() == null) {
            int maxRound = interviewRecordMapper.selectMaxRoundByResumeId(createReqVO.getResumeId());
            record.setRound(maxRound + 1);
        }
        if (record.getResult() == null) {
            record.setResult(0); // 默认待反馈
        }
        interviewRecordMapper.insert(record);
        // 记录跟进
        String content = String.format("安排第%d轮面试：%s",
                record.getRound(),
                record.getRoundName() != null ? record.getRoundName() : "");
        followUpService.createFollowUp(createReqVO.getResumeId(), 2, content, null, null);
        return record.getId();
    }

    @Override
    public void updateInterviewRecord(HrInterviewRecordSaveReqVO updateReqVO) {
        if (interviewRecordMapper.selectById(updateReqVO.getId()) == null) {
            throw exception(HR_INTERVIEW_RECORD_NOT_EXISTS);
        }
        HrInterviewRecordDO updateObj = BeanUtils.toBean(updateReqVO, HrInterviewRecordDO.class);
        interviewRecordMapper.updateById(updateObj);
    }

    @Override
    public void deleteInterviewRecord(Long id) {
        if (interviewRecordMapper.selectById(id) == null) {
            throw exception(HR_INTERVIEW_RECORD_NOT_EXISTS);
        }
        interviewRecordMapper.deleteById(id);
    }

    @Override
    public HrInterviewRecordDO getInterviewRecord(Long id) {
        return interviewRecordMapper.selectById(id);
    }

    @Override
    public List<HrInterviewRecordDO> getInterviewRecordListByResumeId(Long resumeId) {
        return interviewRecordMapper.selectByResumeId(resumeId);
    }

}
