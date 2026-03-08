package cn.iocoder.yudao.module.infra.service.job;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.quartz.config.XxlJobProperties;
import cn.iocoder.yudao.module.infra.controller.admin.job.vo.JobPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.job.vo.JobSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.job.JobDO;
import cn.iocoder.yudao.module.infra.dal.mysql.job.JobMapper;
import cn.iocoder.yudao.module.infra.enums.job.JobStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.*;

/**
 * 定时任务 Service 实现类
 */
@Service
@Validated
@Slf4j
public class JobServiceImpl implements JobService {

    @Resource
    private JobMapper jobMapper;

    @Autowired(required = false)
    private XxlJobProperties xxlJobProperties;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Long createJob(JobSaveReqVO createReqVO) {
        // 校验处理器名字是否重复
        validateHandlerNameUnique(null, createReqVO.getHandlerName());
        // 校验 CRON 表达式
        validateCronExpression(createReqVO.getCronExpression());
        // 创建任务
        JobDO job = BeanUtils.toBean(createReqVO, JobDO.class);
        job.setStatus(JobStatusEnum.NORMAL.getStatus());
        jobMapper.insert(job);
        return job.getId();
    }

    @Override
    public void updateJob(JobSaveReqVO updateReqVO) {
        // 校验存在
        validateJobExists(updateReqVO.getId());
        // 校验 CRON 表达式
        validateCronExpression(updateReqVO.getCronExpression());
        // 更新
        JobDO updateObj = BeanUtils.toBean(updateReqVO, JobDO.class);
        jobMapper.updateById(updateObj);
    }

    @Override
    public void updateJobStatus(Long id, Integer status) {
        // 校验存在
        validateJobExists(id);
        // 更新状态
        JobDO update = new JobDO();
        update.setId(id);
        update.setStatus(status);
        jobMapper.updateById(update);
    }

    @Override
    public void triggerJob(Long id) {
        JobDO job = validateJobExists(id);
        if (xxlJobProperties != null && Boolean.TRUE.equals(xxlJobProperties.getEnabled())) {
            try {
                String addresses = xxlJobProperties.getAdmin().getAddresses();
                String baseUrl = addresses.split(",")[0].trim();
                if (!baseUrl.endsWith("/")) baseUrl += "/";
                String url = baseUrl + "jobinfo/trigger";
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                if (xxlJobProperties.getAccessToken() != null && !xxlJobProperties.getAccessToken().isEmpty()) {
                    headers.set("XXL-JOB-ACCESS-TOKEN", xxlJobProperties.getAccessToken());
                }
                MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
                params.add("id", String.valueOf(id));
                params.add("executorParam", job.getHandlerParam() != null ? job.getHandlerParam() : "");
                HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
                restTemplate.postForObject(url, request, String.class);
            } catch (Exception e) {
                log.warn("[triggerJob] 调用 XXL-Job Admin 触发任务失败 jobId={} handlerName={}, 请确认 infra_job.id 与 xxl_job_info.id 一致: {}",
                        id, job.getHandlerName(), e.getMessage());
            }
        }
    }

    @Override
    public void deleteJob(Long id) {
        validateJobExists(id);
        jobMapper.deleteById(id);
    }

    @Override
    public void deleteJobList(List<Long> ids) {
        jobMapper.deleteBatchIds(ids);
    }

    @Override
    public JobDO getJob(Long id) {
        return jobMapper.selectById(id);
    }

    @Override
    public PageResult<JobDO> getJobPage(JobPageReqVO pageReqVO) {
        return jobMapper.selectPage(pageReqVO);
    }

    @Override
    public List<JobDO> getJobList(JobPageReqVO exportReqVO) {
        return jobMapper.selectPage(exportReqVO).getList();
    }

    @Override
    public List<String> getJobNextTimes(Long id, int count) {
        JobDO job = validateJobExists(id);
        List<String> times = new ArrayList<>(count);
        try {
            CronExpression cron = CronExpression.parse(job.getCronExpression());
            LocalDateTime next = LocalDateTime.now();
            for (int i = 0; i < count; i++) {
                next = cron.next(next);
                if (next != null) {
                    times.add(next.format(FORMATTER));
                }
            }
        } catch (Exception e) {
            // CRON 表达式不合法时返回空
        }
        return times;
    }

    private JobDO validateJobExists(Long id) {
        JobDO job = jobMapper.selectById(id);
        if (job == null) {
            throw exception(JOB_NOT_EXISTS);
        }
        return job;
    }

    private void validateHandlerNameUnique(Long id, String handlerName) {
        JobDO job = jobMapper.selectByHandlerName(handlerName);
        if (job != null && !job.getId().equals(id)) {
            throw exception(JOB_HANDLER_EXISTS);
        }
    }

    private void validateCronExpression(String cronExpression) {
        try {
            CronExpression.parse(cronExpression);
        } catch (Exception e) {
            throw exception(JOB_CRON_EXPRESSION_VALID);
        }
    }

}
