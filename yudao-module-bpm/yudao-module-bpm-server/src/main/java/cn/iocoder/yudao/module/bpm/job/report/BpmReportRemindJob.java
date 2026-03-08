package cn.iocoder.yudao.module.bpm.job.report;

import cn.iocoder.yudao.module.bpm.job.InfraJobStatusChecker;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 汇报催报定时任务
 *
 * <p>每 30 分钟执行一次，检查启用了定时提醒的模板，在模板配置的提醒时间
 * 对比当天已提交的人员，给未提交人员发送催报提醒。</p>
 *
 * <p>管理入口：基础设施 → 定时任务（handler_name = reportRemindJob）</p>
 * <p>可在定时任务页面暂停/开启此任务。</p>
 *
 * <p>当前催报推送逻辑已移除，待后续需要时再实现。</p>
 */
@Component
@Slf4j
public class BpmReportRemindJob {

    private static final String HANDLER_NAME = "reportRemindJob";

    @Resource
    private InfraJobStatusChecker jobStatusChecker;

    /**
     * 每 30 分钟执行一次（整点和半点）
     * 与 infra_job 中注册的 cron 表达式保持一致：0 0/30 * * * ?
     */
    @Scheduled(cron = "0 0/30 * * * ?")
    public void execute() {
        if (!jobStatusChecker.shouldExecute(HANDLER_NAME)) {
            return;
        }
        // 催报推送逻辑已移除，待后续需要时再实现
    }

}
