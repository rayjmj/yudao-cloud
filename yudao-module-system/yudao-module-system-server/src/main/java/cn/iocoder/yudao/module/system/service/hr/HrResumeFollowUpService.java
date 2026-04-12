package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeFollowUpDO;

import java.util.List;

public interface HrResumeFollowUpService {

    /**
     * 创建跟进记录
     */
    Long createFollowUp(Long resumeId, Integer type, String content, Integer oldStatus, Integer newStatus);

    /**
     * 获取简历的跟进记录列表
     */
    List<HrResumeFollowUpDO> getFollowUpListByResumeId(Long resumeId);

}
