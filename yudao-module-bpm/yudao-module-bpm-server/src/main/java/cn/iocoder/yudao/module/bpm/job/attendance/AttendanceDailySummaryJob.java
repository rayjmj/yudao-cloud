package cn.iocoder.yudao.module.bpm.job.attendance;

import cn.iocoder.yudao.module.bpm.job.InfraJobStatusChecker;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceDailyService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 考勤日汇总定时任务
 *
 * <p>每天凌晨 1:00 执行，计算前一天的考勤汇总数据：</p>
 * <ul>
 *   <li>根据打卡记录和排班信息，计算每位员工的出勤状态</li>
 *   <li>判断迟到、早退、缺勤、正常、加班等状态</li>
 *   <li>生成 bpm_attendance_daily 表数据，供日报/月报查询</li>
 * </ul>
 *
 * <p>管理入口：基础设施 → 定时任务</p>
 */
@Component
@Slf4j
public class AttendanceDailySummaryJob {

    private static final String HANDLER_NAME = "attendanceDailySummaryJob";

    @Resource
    private BpmAttendanceDailyService attendanceDailyService;
    @Resource
    private InfraJobStatusChecker jobStatusChecker;

    /**
     * 每天凌晨 1:00 执行日汇总
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void execute() {
        // 检查管理后台的任务状态，暂停则跳过
        if (!jobStatusChecker.shouldExecute(HANDLER_NAME)) {
            return;
        }
        LocalDate yesterday = LocalDate.now().minusDays(1);
        log.info("[AttendanceDailySummaryJob] 开始计算 {} 的考勤日汇总", yesterday);
        try {
            int count = attendanceDailyService.calculateDailySummary(yesterday);
            log.info("[AttendanceDailySummaryJob] 完成 {} 的考勤日汇总，处理 {} 条记录", yesterday, count);
        } catch (Exception e) {
            log.error("[AttendanceDailySummaryJob] 执行失败", e);
        }
    }

}
