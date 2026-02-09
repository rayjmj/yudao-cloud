package cn.iocoder.yudao.module.bpm.job.report;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportTemplateDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.report.BpmReportMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.report.BpmReportTemplateMapper;
import cn.iocoder.yudao.module.bpm.job.InfraJobStatusChecker;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 汇报催报定时任务
 *
 * <p>每 30 分钟执行一次，检查启用了定时提醒的模板，在模板配置的提醒时间
 * 对比当天已提交的人员，给未提交人员发送催报提醒。</p>
 *
 * <p>管理入口：基础设施 → 定时任务（handler_name = reportRemindJob）</p>
 * <p>可在定时任务页面暂停/开启此任务。</p>
 */
@Component
@Slf4j
public class BpmReportRemindJob {

    private static final String HANDLER_NAME = "reportRemindJob";
    private static final int STATUS_ENABLE = 0;
    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    @Resource
    private InfraJobStatusChecker jobStatusChecker;

    @Resource
    private BpmReportTemplateMapper reportTemplateMapper;

    @Resource
    private BpmReportMapper reportMapper;

    /**
     * 每 30 分钟执行一次（整点和半点）
     * 与 infra_job 中注册的 cron 表达式保持一致：0 0/30 * * * ?
     */
    @Scheduled(cron = "0 0/30 * * * ?")
    public void execute() {
        // 1. 检查管理后台的任务状态，暂停则跳过
        if (!jobStatusChecker.shouldExecute(HANDLER_NAME)) {
            return;
        }

        LocalDate today = LocalDate.now();
        String currentHHmm = LocalTime.now().format(HH_MM);

        // 2. 查询所有启用的模板
        List<BpmReportTemplateDO> templates = reportTemplateMapper.selectListByStatus(STATUS_ENABLE);
        for (BpmReportTemplateDO template : templates) {
            // 仅处理开启了定时提醒的模板
            if (!Boolean.TRUE.equals(template.getRemindEnabled())) {
                continue;
            }
            // 匹配提醒时间（精确到半小时窗口：当前 HH:mm 需与模板 remindTime 一致）
            if (template.getRemindTime() == null || !template.getRemindTime().equals(currentHHmm)) {
                continue;
            }

            log.info("[BpmReportRemindJob] 模板 [{}]({}) 在 {} 触发催报",
                    template.getId(), template.getName(), currentHHmm);

            // 3. 查询今天已提交该模板汇报的数量（status=1 已提交）
            Long submittedCount = reportMapper.selectCount(new LambdaQueryWrapperX<BpmReportDO>()
                    .eq(BpmReportDO::getTemplateId, template.getId())
                    .eq(BpmReportDO::getReportDate, today)
                    .eq(BpmReportDO::getStatus, 1));

            log.info("[BpmReportRemindJob] 模板 [{}] 今日已提交 {} 份",
                    template.getName(), submittedCount);

            // TODO: 获取应提交人员列表（可通过部门/角色等配置扩展）
            // TODO: 对比已提交人员，筛选出未提交人员
            // TODO: 通过站内消息/App 推送通知未提交人员
        }
    }

}
