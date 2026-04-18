package cn.iocoder.yudao.module.databi.job;

import cn.iocoder.yudao.module.databi.dal.dataobject.report.ReportScheduleDO;
import cn.iocoder.yudao.module.databi.dal.mysql.report.ReportScheduleMapper;
import cn.iocoder.yudao.module.databi.service.report.ReportScheduleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * DataBI 定时报告发送 Job
 * <p>
 * 定时查询已启用的报表调度，检查 CRON 表达式是否匹配当前时间，
 * 匹配则触发报告生成与发送。
 * <p>
 * 由 XXL-Job 或其他调度框架调用 {@link #execute()} 方法。
 *
 * @author DataBI
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReportScheduleJob {

    private final ReportScheduleMapper reportScheduleMapper;
    private final ReportScheduleService reportScheduleService;

    /**
     * 执行定时报告发送
     */
    public void execute() {
        log.info("[DataBI][ReportScheduleJob] 开始执行定时报告调度");

        try {
            // 1. 查询所有启用的报表调度
            List<ReportScheduleDO> schedules = reportScheduleMapper.selectList(
                    new LambdaQueryWrapper<ReportScheduleDO>()
                            .eq(ReportScheduleDO::getEnabled, true)
                            .isNotNull(ReportScheduleDO::getCronExpr));

            if (schedules.isEmpty()) {
                log.info("[DataBI][ReportScheduleJob] 无启用的定时报告");
                return;
            }

            int sentCount = 0;
            int failedCount = 0;
            LocalDateTime now = LocalDateTime.now();

            for (ReportScheduleDO schedule : schedules) {
                try {
                    // 2. 检查 CRON 表达式是否匹配当前时间
                    if (!shouldExecuteNow(schedule, now)) {
                        continue;
                    }

                    // 3. 触发报告发送
                    log.info("[DataBI][ReportScheduleJob] 触发定时报告: id={}, name={}",
                            schedule.getId(), schedule.getName());
                    reportScheduleService.sendNow(schedule.getId());
                    sentCount++;

                } catch (Exception e) {
                    failedCount++;
                    log.error("[DataBI][ReportScheduleJob] 定时报告发送失败: id={}, name={}, error={}",
                            schedule.getId(), schedule.getName(), e.getMessage(), e);
                }
            }

            log.info("[DataBI][ReportScheduleJob] 定时报告调度完成: total={}, sent={}, failed={}",
                    schedules.size(), sentCount, failedCount);

        } catch (Exception e) {
            log.error("[DataBI][ReportScheduleJob] 定时报告调度任务执行异常", e);
        }
    }

    /**
     * 判断当前时间是否应该执行该调度
     * <p>
     * 使用 Spring CronExpression 解析 CRON 表达式，
     * 判断上次执行到现在之间是否有匹配点。
     */
    private boolean shouldExecuteNow(ReportScheduleDO schedule, LocalDateTime now) {
        try {
            String cronExpr = schedule.getCronExpr();
            if (cronExpr == null || cronExpr.isBlank()) {
                return false;
            }

            CronExpression cron = CronExpression.parse(cronExpr);

            // 基准时间：上次发送时间，或 1 小时前（首次执行）
            LocalDateTime baseTime = schedule.getLastSendTime();
            if (baseTime == null) {
                baseTime = now.minusHours(1);
            }

            // 计算下一次匹配时间
            LocalDateTime nextExecution = cron.next(baseTime);
            if (nextExecution == null) {
                return false;
            }

            // 如果下一次匹配时间在当前时间之前或等于，则应该执行
            // 允许 5 分钟的误差窗口
            return !nextExecution.isAfter(now) &&
                    ChronoUnit.MINUTES.between(nextExecution, now) <= 5;

        } catch (Exception e) {
            log.warn("[DataBI][ReportScheduleJob] CRON 表达式解析失败: id={}, cron={}, error={}",
                    schedule.getId(), schedule.getCronExpr(), e.getMessage());
            return false;
        }
    }

}
