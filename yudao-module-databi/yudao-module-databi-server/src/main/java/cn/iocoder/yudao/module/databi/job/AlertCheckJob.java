package cn.iocoder.yudao.module.databi.job;

import cn.iocoder.yudao.module.databi.dal.dataobject.alert.AlertLogDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.alert.AlertRuleDO;
import cn.iocoder.yudao.module.databi.dal.mysql.alert.AlertRuleMapper;
import cn.iocoder.yudao.module.databi.engine.alert.AlertCheckEngine;
import cn.iocoder.yudao.module.databi.engine.alert.AlertNotifier;
import cn.iocoder.yudao.module.databi.service.alert.AlertLogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * DataBI 告警检查 Job
 * <p>
 * 定时查询已启用的告警规则，检查 CRON 表达式是否匹配当前时间，
 * 匹配则执行告警检查，触发后发送通知并记录日志。
 * <p>
 * 由 XXL-Job 或其他调度框架调用 {@link #execute()} 方法。
 *
 * @author DataBI
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AlertCheckJob {

    private final AlertRuleMapper alertRuleMapper;
    private final AlertCheckEngine alertCheckEngine;
    private final AlertNotifier alertNotifier;
    private final AlertLogService alertLogService;

    /**
     * 执行告警检查
     */
    public void execute() {
        log.info("[DataBI][AlertCheckJob] 开始执行告警规则检查");

        try {
            // 1. 查询所有启用的告警规则
            List<AlertRuleDO> rules = alertRuleMapper.selectList(
                    new LambdaQueryWrapper<AlertRuleDO>()
                            .eq(AlertRuleDO::getEnabled, true)
                            .isNotNull(AlertRuleDO::getCheckCron));

            if (rules.isEmpty()) {
                log.info("[DataBI][AlertCheckJob] 无启用的告警规则");
                return;
            }

            int checkedCount = 0;
            int triggeredCount = 0;
            int failedCount = 0;
            LocalDateTime now = LocalDateTime.now();

            for (AlertRuleDO rule : rules) {
                try {
                    // 2. 检查 CRON 表达式是否匹配当前时间
                    if (!shouldCheckNow(rule, now)) {
                        continue;
                    }

                    // 3. 执行告警检查
                    log.info("[DataBI][AlertCheckJob] 检查告警规则: id={}, name={}",
                            rule.getId(), rule.getName());

                    AlertCheckEngine.AlertCheckResult result = alertCheckEngine.check(rule);
                    checkedCount++;

                    if (!result.isSuccess()) {
                        log.warn("[DataBI][AlertCheckJob] 告警检查失败: ruleId={}, error={}",
                                rule.getId(), result.getErrorMessage());
                        failedCount++;
                        continue;
                    }

                    // 4. 判断是否触发告警
                    if (result.isTriggered()) {
                        // 4.1 检查冷却时间
                        if (isInCooldown(rule, now)) {
                            log.info("[DataBI][AlertCheckJob] 告警触发但在冷却期内，跳过通知: ruleId={}",
                                    rule.getId());
                            continue;
                        }

                        // 4.2 发送告警通知
                        try {
                            alertNotifier.notify(rule, result);
                            triggeredCount++;

                            // 4.3 更新最后触发时间
                            rule.setLastTriggerTime(now);
                            alertRuleMapper.updateById(rule);

                            // 4.4 记录告警日志
                            saveAlertLog(rule, result, 1, "告警通知已发送");

                        } catch (Exception e) {
                            log.error("[DataBI][AlertCheckJob] 告警通知发送失败: ruleId={}",
                                    rule.getId(), e);
                            saveAlertLog(rule, result, 2, "通知发送失败: " + e.getMessage());
                        }
                    }

                } catch (Exception e) {
                    failedCount++;
                    log.error("[DataBI][AlertCheckJob] 告警规则检查异常: ruleId={}, name={}, error={}",
                            rule.getId(), rule.getName(), e.getMessage(), e);
                }
            }

            log.info("[DataBI][AlertCheckJob] 告警检查完成: total={}, checked={}, triggered={}, failed={}",
                    rules.size(), checkedCount, triggeredCount, failedCount);

        } catch (Exception e) {
            log.error("[DataBI][AlertCheckJob] 告警检查任务执行异常", e);
        }
    }

    /**
     * 判断当前时间是否应该执行该规则的检查
     */
    private boolean shouldCheckNow(AlertRuleDO rule, LocalDateTime now) {
        try {
            String cronExpr = rule.getCheckCron();
            if (cronExpr == null || cronExpr.isBlank()) {
                return false;
            }

            CronExpression cron = CronExpression.parse(cronExpr);

            // 基准时间：上次触发时间，或 1 小时前
            LocalDateTime baseTime = rule.getLastTriggerTime();
            if (baseTime == null) {
                baseTime = now.minusHours(1);
            }

            LocalDateTime nextExecution = cron.next(baseTime);
            if (nextExecution == null) {
                return false;
            }

            // 允许 5 分钟的误差窗口
            return !nextExecution.isAfter(now) &&
                    ChronoUnit.MINUTES.between(nextExecution, now) <= 5;

        } catch (Exception e) {
            log.warn("[DataBI][AlertCheckJob] CRON 表达式解析失败: ruleId={}, cron={}, error={}",
                    rule.getId(), rule.getCheckCron(), e.getMessage());
            return false;
        }
    }

    /**
     * 判断告警规则是否在冷却期内
     */
    private boolean isInCooldown(AlertRuleDO rule, LocalDateTime now) {
        if (rule.getLastTriggerTime() == null || rule.getCooldownMinutes() == null
                || rule.getCooldownMinutes() <= 0) {
            return false;
        }
        LocalDateTime cooldownEnd = rule.getLastTriggerTime().plusMinutes(rule.getCooldownMinutes());
        return now.isBefore(cooldownEnd);
    }

    /**
     * 保存告警日志
     */
    private void saveAlertLog(AlertRuleDO rule, AlertCheckEngine.AlertCheckResult result,
                              int notifyResult, String notifyMessage) {
        try {
            AlertLogDO alertLog = AlertLogDO.builder()
                    .ruleId(rule.getId())
                    .triggerValue(result.getCurrentValue())
                    .threshold(result.getThreshold())
                    .notifyResult(notifyResult)
                    .notifyMessage(notifyMessage)
                    .build();
            alertLogService.createLog(alertLog);
        } catch (Exception e) {
            log.error("[DataBI][AlertCheckJob] 保存告警日志失败: ruleId={}", rule.getId(), e);
        }
    }

}
