package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrInterviewRecordSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrInterviewRecordDO;

import java.util.List;

public interface HrInterviewRecordService {

    Long createInterviewRecord(HrInterviewRecordSaveReqVO createReqVO);

    void updateInterviewRecord(HrInterviewRecordSaveReqVO updateReqVO);

    void deleteInterviewRecord(Long id);

    HrInterviewRecordDO getInterviewRecord(Long id);

    List<HrInterviewRecordDO> getInterviewRecordListByResumeId(Long resumeId);

}
