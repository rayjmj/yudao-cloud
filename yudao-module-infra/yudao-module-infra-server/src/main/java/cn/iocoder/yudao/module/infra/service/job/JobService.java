package cn.iocoder.yudao.module.infra.service.job;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.infra.controller.admin.job.vo.JobPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.job.vo.JobSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.job.JobDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 定时任务 Service 接口
 */
public interface JobService {

    Long createJob(@Valid JobSaveReqVO createReqVO);

    void updateJob(@Valid JobSaveReqVO updateReqVO);

    void updateJobStatus(Long id, Integer status);

    void triggerJob(Long id);

    void deleteJob(Long id);

    void deleteJobList(List<Long> ids);

    JobDO getJob(Long id);

    PageResult<JobDO> getJobPage(JobPageReqVO pageReqVO);

    List<JobDO> getJobList(JobPageReqVO exportReqVO);

    /**
     * 获取定时任务的下 n 次执行时间
     */
    List<String> getJobNextTimes(Long id, int count);

}
